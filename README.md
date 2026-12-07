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

```mermaid
flowchart TB
    Client["Client Web / Mobile (Angular :4200)"]

    subgraph Infra["Services Techniques"]
        Gateway["gateway-service (Spring Cloud Gateway :8080)"]
        Eureka["discovery-service (Eureka :8761)"]
        Config["config-service (Spring Cloud Config :8888)"]
        Axon["Axon Server (Event Store & Message Broker :8124 / :8024)"]
    end

    subgraph Business["Micro-services Metier (CQRS + Event Sourcing)"]
        subgraph Ben["beneficiary-service"]
            BenCmd["Command Side (BeneficiaryAggregate)"]
            BenQry["Query Side (Projections + REST/MCP)"]
            BenDB[("H2 DB (Beneficiaries)")]
        end

        subgraph Vir["virement-service"]
            VirCmd["Command Side (VirementAggregate)"]
            VirQry["Query Side (Projections + REST/MCP)"]
            VirDB[("H2 DB (Virements)")]
        end
    end

    subgraph AI["Couche Agentique"]
        Chat["chat-bot-service (Spring AI / LLM)"]
    end

    Client -->|HTTP / REST| Gateway
    Gateway -->|lb://beneficiary-service| BenCmd
    Gateway -->|lb://beneficiary-service| BenQry
    Gateway -->|lb://virement-service| VirCmd
    Gateway -->|lb://virement-service| VirQry
    Gateway -->|lb://chat-bot-service| Chat

    BenCmd -->|Events / Commands| Axon
    Axon -->|Events| BenQry
    BenQry --> BenDB

    VirCmd -->|Events / Commands| Axon
    Axon -->|Events| VirQry
    VirQry --> VirDB

    Chat -->|MCP Protocol| BenQry
    Chat -->|MCP Protocol| VirQry

    Gateway -.->|Discovery| Eureka
    BenCmd -.->|Register| Eureka
    VirCmd -.->|Register| Eureka
    Chat -.->|Register| Eureka

    Gateway -.->|Config| Config
    BenCmd -.->|Config| Config
    VirCmd -.->|Config| Config
    Chat -.->|Config| Config
```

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

```mermaid
classDiagram
    class TypePersonne {
        <<enumeration>>
        PHYSIQUE
        MORALE
    }

    class TypeVirement {
        <<enumeration>>
        NORMAL
        INSTANTANE
    }

    class StatutVirement {
        <<enumeration>>
        PENDING
        EXECUTED
        REJECTED
        CANCELED
    }

    class BeneficiaryAggregate {
        -String beneficiaryId
        -String nom
        -String prenom
        -String rib
        -TypePersonne type
        +BeneficiaryAggregate(CreateBeneficiaryCommand cmd)
        +on(BeneficiaryCreatedEvent event)
        -boolean isValidRib(String rib)
    }

    class Beneficiary {
        <<Entity / Query Side>>
        -String id
        -String nom
        -String prenom
        -String rib
        -TypePersonne type
    }

    class CreateBeneficiaryCommand {
        <<Command>>
        +String id
        +String nom
        +String prenom
        +String rib
        +TypePersonne type
    }

    class BeneficiaryCreatedEvent {
        <<Event>>
        +String id
        +String nom
        +String prenom
        +String rib
        +TypePersonne type
    }

    class BeneficiaryProjection {
        -BeneficiaryRepository repository
        +on(BeneficiaryCreatedEvent event)
        +handle(GetAllBeneficiariesQuery query) List~Beneficiary~
        +handle(GetBeneficiaryByIdQuery query) Beneficiary
    }

    class VirementAggregate {
        -String virementId
        -String beneficiaryId
        -String sourceAccountRib
        -Double amount
        -String description
        -LocalDateTime date
        -TypeVirement type
        -StatutVirement status
        +VirementAggregate(CreateVirementCommand cmd)
        +handle(UpdateVirementStatusCommand cmd)
        +on(VirementCreatedEvent event)
        +on(VirementStatusUpdatedEvent event)
        -boolean hasSufficientBalance(String rib, Double amount)
        -boolean isTransitionAllowed(StatutVirement current, StatutVirement target)
    }

    class Virement {
        <<Entity / Query Side>>
        -String id
        -String beneficiaryId
        -String sourceAccountRib
        -Double amount
        -String description
        -LocalDateTime date
        -TypeVirement type
        -StatutVirement status
    }

    class CreateVirementCommand {
        <<Command>>
        +String id
        +String beneficiaryId
        +String sourceAccountRib
        +Double amount
        +String description
        +LocalDateTime date
        +TypeVirement type
    }

    class UpdateVirementStatusCommand {
        <<Command>>
        +String id
        +StatutVirement newStatus
    }

    class VirementCreatedEvent {
        <<Event>>
        +String id
        +String beneficiaryId
        +String sourceAccountRib
        +Double amount
        +String description
        +LocalDateTime date
        +TypeVirement type
        +StatutVirement status
    }

    class VirementStatusUpdatedEvent {
        <<Event>>
        +String id
        +StatutVirement status
    }

    class VirementProjection {
        -VirementRepository repository
        +on(VirementCreatedEvent event)
        +on(VirementStatusUpdatedEvent event)
        +handle(GetAllVirementsQuery query) List~Virement~
        +handle(GetVirementByIdQuery query) Virement
    }

    class ChatBotService {
        -ChatClient chatClient
        -McpSyncClient mcpBeneficiaryClient
        -McpSyncClient mcpVirementClient
        +String ask(String prompt)
    }

    class ChatBotController {
        -ChatBotService chatBotService
        +String chat(String message)
    }

    BeneficiaryAggregate --> TypePersonne
    Beneficiary --> TypePersonne
    BeneficiaryAggregate ..> CreateBeneficiaryCommand : handles
    BeneficiaryAggregate ..> BeneficiaryCreatedEvent : emits
    BeneficiaryProjection ..> BeneficiaryCreatedEvent : listens
    BeneficiaryProjection --> Beneficiary : persists

    VirementAggregate --> TypeVirement
    VirementAggregate --> StatutVirement
    Virement --> TypeVirement
    Virement --> StatutVirement
    Virement "0..*" --> "1" Beneficiary : beneficiaryId

    VirementAggregate ..> CreateVirementCommand : handles
    VirementAggregate ..> UpdateVirementStatusCommand : handles
    VirementAggregate ..> VirementCreatedEvent : emits
    VirementAggregate ..> VirementStatusUpdatedEvent : emits
    VirementProjection ..> VirementCreatedEvent : listens
    VirementProjection ..> VirementStatusUpdatedEvent : listens
    VirementProjection --> Virement : persists

    ChatBotController --> ChatBotService
    ChatBotService ..> BeneficiaryProjection : MCP Tools
    ChatBotService ..> VirementProjection : MCP Tools
```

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
- **Axon Server Overview & Event Store** : [02-axon-server-overview.png](docs/screenshots/02-axon-server-overview.png) · [02b-axon-server-eventstore.png](docs/screenshots/02b-axon-server-eventstore.png)
- **Swagger UI (Tests Command & Query)** :
  - [swagger-test-beneficiary-post-201.png](docs/screenshots/swagger-test-beneficiary-post-201.png)
  - [swagger-test-beneficiary-get-200.png](docs/screenshots/swagger-test-beneficiary-get-200.png)
  - [swagger-test-virement-post-201.png](docs/screenshots/swagger-test-virement-post-201.png)
  - [swagger-test-virement-post-400.png](docs/screenshots/swagger-test-virement-post-400.png)
  - [swagger-test-virement-get-200.png](docs/screenshots/swagger-test-virement-get-200.png)
- **API Gateway (`:8080`)** : [gateway-browser-beneficiaries.png](docs/screenshots/gateway-browser-beneficiaries.png) · [gateway-browser-virements.png](docs/screenshots/gateway-browser-virements.png) · [gateway-test-beneficiaries.png](docs/screenshots/gateway-test-beneficiaries.png) · [gateway-test-virements.png](docs/screenshots/gateway-test-virements.png)
- **Frontend Angular** : [08-angular-virements.png](docs/screenshots/08-angular-virements.png) · [09-angular-beneficiaries.png](docs/screenshots/09-angular-beneficiaries.png) · [10-angular-chatbot.png](docs/screenshots/10-angular-chatbot.png)

---

## Sécurité & DevOps

- **Pipeline CI/CD** : [ci-cd.yml](.github/workflows/ci-cd.yml) (build & tests Maven, build Angular, packaging Docker Compose).
- **Architecture de Sécurité** : détaillée dans [docs/securite.md](docs/securite.md) (OAuth 2.0 / OIDC avec Keycloak + PKCE, RBAC, mTLS inter-services, TLS gRPC & token Axon Server).

```mermaid
flowchart LR
    User["Client Angular (:4200)"] -->|"1. Login OIDC + PKCE"| KC["Keycloak (OAuth2 / OIDC)"]
    KC -->|"2. JWT (RS256)"| User
    User -->|"3. HTTPS + Bearer JWT"| GW["gateway-service (Resource Server)"]
    GW -.->|"JWKS Verify"| KC

    subgraph PrivateNet["Reseau Prive bank-network (mTLS)"]
        GW -->|"JWT + mTLS"| Ben["beneficiary-service"]
        GW -->|"JWT + mTLS"| Vir["virement-service"]
        GW -->|"JWT + mTLS"| Chat["chat-bot-service"]
        Chat -->|"MCP SSE + mTLS + Token"| Ben
        Chat -->|"MCP SSE + mTLS + Token"| Vir
        Ben -->|"gRPC TLS + Axon Token"| Axon["Axon Server"]
        Vir -->|"gRPC TLS + Axon Token"| Axon
    end
```
