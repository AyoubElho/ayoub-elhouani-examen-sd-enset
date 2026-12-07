# 9. Proposition d'Architecture de Sécurité pour le Système Distribué

Pour sécuriser l'application bancaire distribuée (Frontend Angular, API Gateway, Microservices CQRS/Event Sourcing, Axon Server et Assistant MCP), nous proposons une architecture **Zero-Trust** reposant sur trois piliers :

## 9.1 Authentification (OAuth 2.0 / OpenID Connect avec Keycloak)

- **Serveur d'identité centralisé (Keycloak)** : Gère les identités des utilisateurs (clients bancaires, conseillers, administrateurs) et délivre des jetons **JWT (JSON Web Token)** signés en **RS256** (clé asymétrique).
- **Flux côté Frontend Angular** : Utilisation du flux **Authorization Code with PKCE** (via `angular-auth-oidc-client` ou `keycloak-angular`). Le client obtient un `Access Token` (durée courte, ex. 5 min) et un `Refresh Token` sans jamais manipuler de secret client.
  - **Validation à l'entrée** : `gateway-service` agit comme **OAuth2 Resource Server** (Spring Security réactif). Il vérifie la signature du JWT auprès du endpoint JWKS de Keycloak avant de router toute requête.

## 9.2 Contrôle des Accès (RBAC & Autorisation Granulaire)

- **Rôles métier (RBAC)** définis dans le claim `realm_access.roles` du JWT :
  - `ROLE_CLIENT` : Peut consulter ses bénéficiaires, créer un bénéficiaire, émettre un virement (`PENDING`), annuler ses propres virements (`CANCELED`) et interroger `chat-bot-service`.
  - `ROLE_AGENT` : Peut valider (`EXECUTED`) ou rejeter (`REJECTED`) les virements en attente.
  - `ROLE_ADMIN` : Accès à l'administration technique (Eureka, Axon Server, Config).
- **Application dans les microservices** :
  - Chaque microservice (`beneficiary-service`, `virement-service`, `chat-bot-service`) valide également le JWT propagé (`spring-boot-starter-oauth2-resource-server`) et applique `@PreAuthorize("hasRole(...)")` sur les contrôleurs **Command** et **Query**.
  - **Sécurisation MCP** : `chat-bot-service` transmet le contexte de sécurité (JWT ou jeton de service) lors des appels SSE vers les serveurs MCP de `beneficiary-service` et `virement-service` afin que l'assistant IA ne puisse accéder qu'aux données autorisées pour l'utilisateur connecté (principe du moindre privilège).

## 9.3 Protection des Communications Entre Services

1. **TLS 1.3 (HTTPS) en périphérie** : Chiffrement de bout en bout entre le navigateur Angular et `gateway-service`.
2. **mTLS (Mutual TLS) en interne** : Chaque microservice possède un certificat X.509 (géré via un Service Mesh comme Istio/Linkerd ou via des keystores Spring Boot). Avant tout échange (REST, MCP SSE), les deux services authentifient mutuellement leur certificat.
3. **Sécurisation d'Axon Server (Event Store & Broker)** :
   - Activation du chiffrement **SSL/TLS sur le port gRPC (`8124`)**.
   - Authentification par jeton d'accès (`axon.axonserver.accesscontrol.enabled=true` et `axon.axonserver.token`) pour empêcher tout service non autorisé de lire ou publier des événements bancaires.
4. **Isolation réseau & Gestion des secrets** :
   - Dans Docker/Kubernetes, seul `gateway-service` (`:8080`) est exposé à l'extérieur ; les microservices métier, H2, Eureka, Config Server et Axon Server restent confinés dans le réseau privé `bank-network`.
   - Les secrets (clés API LLM, mots de passe, tokens Axon) sont injectés via variables d'environnement / **HashiCorp Vault** (couplé à `config-service`), jamais stockés en clair dans Git.

## 9.4 Diagramme d'Architecture de Sécurité

![Architecture de Sécurité](../images/security-architecture.png)
