# Examen Systèmes Distribués Agentiques — Banking POC

Application web bancaire (POC) permettant la gestion des **bénéficiaires**, des **virements** et l'interaction avec un **assistant conversationnel IA**, basée sur une architecture **microservices** mettant en œuvre **CQRS**, **Event Sourcing** et le protocole **MCP (Model Context Protocol)**.

---

## Stack Technique

| Couche | Technologies |
| --- | --- |
| **Backend & CQRS / ES** | Java 21, Spring Boot `3.4.3`, Axon Framework `4.10.3`, Axon Server |
| **Spring Cloud** | Spring Cloud `2024.0.1` (Eureka Discovery, Config Server, Reactive Gateway) |
| **IA & Protocole MCP** | Spring AI `1.0.0` (MCP Server WebMVC SSE & MCP Client) |
| **Persistance** | H2 Database (Query Side par microservice) + Axon Event Store |
| **Frontend** | Angular (`frontend-angular`) |
| **DevOps** | Docker, Docker Compose, GitHub Actions |

---

## Architecture Technique

![Architecture Technique](docs/images/architecture.png)

### Modules du Projet

| Module | Rôle | Port |
| --- | --- | --- |
| `discovery-service` | Serveur de découverte Eureka | `8761` |
| `config-service` | Serveur de configuration centralisée (profil `native`) | `8888` |
| `gateway-service` | API Gateway réactive (Spring Cloud Gateway + CORS) | `8080` |
| `beneficiary-service` | Gestion des bénéficiaires (CQRS, Event Sourcing, Serveur MCP) | `8081` |
| `virement-service` | Gestion des virements (CQRS, Event Sourcing, Serveur MCP) | `8082` |
| `chat-bot-service` | Assistant conversationnel connecté aux services métier via MCP | `8083` |
| `frontend-angular` | Interface web Angular intégrée via la passerelle API | `4200` |
| `axon-server` | Message Broker (Commands/Events/Queries) & Event Store | `8024` / `8124` |

---

## Diagramme de Classes Global

![Diagramme de Classes Global](docs/images/class-diagram.png)

---

## Fonctionnalités & Règles Métier

### 1. `beneficiary-service`
- Entité : `id`, `nom`, `prenom`, `rib`, `type` (`PHYSIQUE` | `MORALE`).
- **Validation métier** : vérification du format RIB à 24 chiffres dans `BeneficiaryAggregate` (méthode privée simulant le service REST externe, rejetant les RIB invalides avec `InvalidRibException`).
- **Endpoints** :
  - `POST /api/commands/beneficiaries`
  - `GET /api/queries/beneficiaries`
  - `GET /api/queries/beneficiaries/{id}`
  - `GET /api/queries/beneficiaries/rib/{rib}`
- **Outils MCP exposés (`/sse`)** : `getAllBeneficiaries`, `getBeneficiaryById`, `getBeneficiaryByRib`.

### 2. `virement-service`
- Entité : `id`, `beneficiaryId`, `sourceAccountRib`, `amount`, `description`, `date`, `type` (`NORMAL` | `INSTANTANE`), `status` (`PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`).
- **Règles métier** :
  - Montant strictement supérieur à `100 DH` (`InvalidAmountException`).
  - Vérification du solde du compte source via méthode privée (`InsufficientBalanceException`).
  - Machine à états : `PENDING` → `EXECUTED` | `REJECTED` | `CANCELED` (les états finaux verrouillent toute transition ultérieure avec `InvalidStateTransitionException`).
- **Endpoints** :
  - `POST /api/commands/virements`
  - `PATCH /api/commands/virements/{id}/status`
  - `GET /api/queries/virements`
  - `GET /api/queries/virements/{id}`
  - `GET /api/queries/virements/beneficiary/{beneficiaryId}`
- **Outils MCP exposés (`/sse`)** : `getAllVirements`, `getVirementById`, `getVirementsByBeneficiary`.

### 3. `chat-bot-service`
- Agent IA (`BankAiAgent`) relié en SSE aux deux serveurs MCP métier pour répondre en langage naturel aux questions des utilisateurs.
- **Endpoints** : `GET /api/chatbot/chat?message=...` et `POST /api/chatbot/chat`.

---

## Démarrage Rapide

### Option A — Via Docker Compose

```bash
mvn clean package -DskipTests
docker compose up --build -d
```

### Option B — En local (Maven + Axon Server Docker + Angular)

```bash
# 1. Démarrer Axon Server
docker run -d --name axon-server -p 8024:8024 -p 8124:8124 -e AXONIQ_AXONSERVER_STANDALONE=true axoniq/axonserver:latest

# 2. Compiler et exécuter les tests
mvn clean test

# 3. Démarrer les services techniques puis métier
mvn spring-boot:run -pl discovery-service
mvn spring-boot:run -pl config-service
mvn spring-boot:run -pl gateway-service
mvn spring-boot:run -pl beneficiary-service
mvn spring-boot:run -pl virement-service
mvn spring-boot:run -pl chat-bot-service

# 4. Démarrer le frontend Angular
cd frontend-angular && npm install && npx ng serve --port 4200
```

---

## Tests & Vérification

### Tests Automatisés (`mvn test`)
- `beneficiary-service` : **5/5 tests réussis** (`BeneficiaryAggregateTest` + `BeneficiaryProjectionIntegrationTest`).
- `virement-service` : **6/6 tests réussis** (`VirementAggregateTest` + `VirementProjectionIntegrationTest`).

### Captures d'Écran (`docs/screenshots/`)
- **Eureka Discovery** : [01-eureka-discovery.png](docs/screenshots/01-eureka-discovery.png)
- **Axon Server Overview & Event Store** : [img.png](docs/screenshots/img.png) · [img_1.png](docs/screenshots/img_1.png)
- **Swagger UI (Tests Command & Query)** :
  - [swagger-test-beneficiary-post-201.png](docs/screenshots/swagger-test-beneficiary-post-201.png)
  - [swagger-test-beneficiary-get-200.png](docs/screenshots/swagger-test-beneficiary-get-200.png)
  - [swagger-test-virement-post-201.png](docs/screenshots/swagger-test-virement-post-201.png)
  - [swagger-test-virement-post-400.png](docs/screenshots/swagger-test-virement-post-400.png)
  - [swagger-test-virement-get-200.png](docs/screenshots/swagger-test-virement-get-200.png)
- **API Gateway (`:8080`)** : [gateway-test-beneficiaries.png](docs/screenshots/gateway-test-beneficiaries.png) · [gateway-test-virements.png](docs/screenshots/gateway-test-virements.png)
- **Frontend Angular** : [08-angular-virements.png](docs/screenshots/08-angular-virements.png) · [09-angular-beneficiaries.png](docs/screenshots/09-angular-beneficiaries.png) · [10-angular-chatbot.png](docs/screenshots/10-angular-chatbot.png)

---

## Sécurité & DevOps

- **Pipeline CI/CD** : [ci-cd.yml](.github/workflows/ci-cd.yml) (build & tests Maven, build Angular, packaging Docker Compose).
- **Architecture de Sécurité** : détaillée dans [docs/securite.md](docs/securite.md) (OAuth 2.0 / OIDC avec Keycloak + PKCE, RBAC, mTLS inter-services, TLS gRPC & token Axon Server).

![Architecture de Sécurité](docs/images/security-architecture.png)
