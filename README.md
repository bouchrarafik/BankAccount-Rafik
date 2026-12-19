# BankAccount-Rafik — CQRS & Event Sourcing avec Axon

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F?logo=springboot&logoColor=white)
![Axon Framework](https://img.shields.io/badge/Axon%20Framework-4.13.2-1565C0)
![Maven](https://img.shields.io/badge/Maven-multi--modules-C71A36?logo=apachemaven&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

## Sommaire

1. [Présentation](#1-présentation)
2. [Architecture et modules](#2-architecture-et-modules)
3. [Technologies](#3-technologies)
4. [Installation et lancement](#4-installation-et-lancement)
5. [Tests fonctionnels](#5-tests-fonctionnels)
6. [Captures d'écran](#6-captures-décran)
7. [Informations académiques](#7-informations-académiques)

---

## 1. Présentation

Application bancaire distribuée qui gère des comptes (création, activation, crédit, débit,
suspension) selon deux patterns :

- **CQRS** : les écritures et les lectures sont traitées par deux microservices distincts ;
- **Event Sourcing** : chaque modification est stockée comme un événement immuable, et l'état d'un
  compte est reconstruit en rejouant ses événements.

| Opération | Règle métier |
|---|---|
| Création | Solde initial > 0, statut initial `CREATED` |
| Changement de statut | Nouveau statut ≠ statut courant (`CREATED`, `ACTIVATED`, `SUSPENDED`, `BLOCKED`) |
| Crédit | Montant > 0, compte `ACTIVATED` |
| Débit | Montant > 0, compte `ACTIVATED`, solde suffisant |

## 2. Architecture et modules

Les deux services ne s'appellent jamais directement : ils communiquent par messages via **Axon Server**.

```mermaid
flowchart LR
    Client([Client HTTP / Swagger UI])
    subgraph CMD["ebank-command-service :8077"]
        CC[EbankCommandController]
        AGG[AccountAggregate]
    end
    subgraph AXON["Axon Server :8124 gRPC / :8024 UI"]
        CB{{Command bus}}
        ES[(Event Store)]
        QB{{Query bus}}
    end
    subgraph QRY["ebank-query-service :8078"]
        QC[AccountQueryController]
        EH[AccountServiceEventHandler]
        REPO[AccountRepository<br/>TransactionRepository]
        H2[(H2 accounts-query-db)]
    end
    PG[(PostgreSQL :5433)]

    Client -- "POST /command/accounts/*" --> CC
    CC -- "CommandGateway" --> CB
    CB -- "@CommandHandler" --> AGG
    AGG -- "AggregateLifecycle.apply()" --> ES
    ES -.->|"rejeu @EventSourcingHandler"| AGG
    CC -- "GET /eventStore/{id} : EventStore.readEvents()" --> ES
    ES -- "@EventHandler" --> EH
    EH -- "save() / findAll()" --> REPO
    REPO --> H2
    Client -- "GET /query/accounts/all" --> QC
    QC -- "QueryGateway : GetAllAccounts" --> QB
    QB -- "@QueryHandler" --> EH
    CMD -.->|"datasource JPA"| PG
```

- **`AccountAggregate`** : reçoit les commandes (`@CommandHandler`), vérifie les règles métier et émet les
  événements avec `AggregateLifecycle.apply()`. Son état (solde, devise, statut) est reconstruit par les
  méthodes `@EventSourcingHandler` à partir de l'Event Store d'Axon Server.
- **`EbankCommandController`** : envoie les commandes via le `CommandGateway` et expose
  `GET /command/accounts/eventStore/{accountId}`, qui lit directement le flux du compte dans l'`EventStore`.
- **`AccountServiceEventHandler`** : met à jour le modèle de lecture (`@EventHandler`) via `AccountRepository`
  (`BankAccount`) et `TransactionRepository` (`AccountTransaction`), et répond aussi à la requête
  `GetAllAccounts` (`@QueryHandler`, `accountRepository.findAll()`).
- **`AccountQueryController`** : n'accède pas directement aux repositories ; il envoie `GetAllAccounts` via le
  `QueryGateway`, qu'Axon Server route vers le `@QueryHandler`.

Chaque commande acceptée produit un événement : `CreateAccountCommand` → `AccountCreatedEvent`,
`CreditAccountCommand` → `AccountCreditedEvent`, `DebitAccountCommand` → `AccountDebitedEvent`,
`ChangeAccountStatusCommand` → `AccountStatusChangedEvent`. Le modèle de lecture est mis à jour de
façon asynchrone (cohérence à terme).

| Module | Rôle | Port |
|---|---|---|
| `ebank-commons-api` | Contrat partagé : 4 événements + enum `AccountStatus` | — |
| `ebank-command-service` | Écriture : commandes, agrégat `AccountAggregate`, consultation de l'Event Store (stocké dans Axon Server) ; datasource PostgreSQL | 8077 |
| `ebank-query-service` | Lecture : projections JPA (`BankAccount`, `AccountTransaction`) et requêtes | 8078 |

### Module `ebank-command-service`

Packages `aggregates`, `commands`, `controllers` et `dtos` (records Java).

![Module ebank-command-service](docs/screenshots/01-command-service.png.png)

### Module `ebank-commons-api`

Événements et énumération `AccountStatus` partagés par les deux services.

![Module ebank-commons-api](docs/screenshots/commons-api-02.png)

### Module `ebank-query-service`

Packages `controllers`, `entities`, `handlers`, `queries` et `repository`.

![Module ebank-query-service](docs/screenshots/query-service.png-03.png)

## 3. Technologies

| Technologie | Version |
|---|---|
| Java | 21 |
| Spring Boot (Web MVC, Data JPA, Actuator) | 4.1.3 |
| Spring Cloud (Config, Eureka client — désactivés dans `application.properties`) | 2025.1.5 |
| Axon Framework / Axon Server | 4.13.2 / `axoniq/axonserver:latest-jdk-17` |
| PostgreSQL + pgAdmin 4 | `postgres:17` / `dpage/pgadmin4` |
| H2 (modèle de lecture, en mémoire) | géré par Spring Boot |
| SpringDoc OpenAPI (Swagger UI) | 3.2.0 (command) / 3.2.1 (query) |
| Maven Wrapper | 3.3.4 (Maven 3.10.2) |
| Lombok, Docker Compose | — |

## 4. Installation et lancement

**Prérequis :** JDK 21, Docker Desktop. Maven n'a pas besoin d'être installé : chaque service fournit
le wrapper `mvnw.cmd`. Commandes pour **Windows PowerShell**, à exécuter depuis la racine du projet.

```powershell
# 1. Infrastructure : PostgreSQL (5433), pgAdmin (8088), Axon Server (8024 UI, 8124 gRPC, 8224)
docker compose up -d

# 2. Build des trois modules (installe ebank-commons-api dans le dépôt Maven local)
.\ebank-command-service\mvnw.cmd clean install -DskipTests
# équivalent si Maven est installé : mvn clean install -DskipTests
```

Axon Server doit être démarré avant les services (`axon.axonserver.servers=localhost:8124`).
Lancer ensuite chaque service dans **son propre terminal** :

```powershell
# Terminal 1 — Command Service (http://localhost:8077)
cd ebank-command-service
.\mvnw.cmd spring-boot:run
```

```powershell
# Terminal 2 — Query Service (http://localhost:8078)
cd ebank-query-service
.\mvnw.cmd spring-boot:run
```

| URL | Usage |
|---|---|
| <http://localhost:8077/swagger-ui.html> | Swagger du Command Service |
| <http://localhost:8078/swagger-ui.html> | Swagger du Query Service |
| <http://localhost:8024> | Tableau de bord Axon Server |
| <http://localhost:8078/h2-console> | Console H2 (`jdbc:h2:mem:accounts-query-db`) |

### Conteneurs Docker

Conteneurs `postgres-1` (`5433:5432`) et `pgadmin4-1` (`8088:80`) du projet en cours d'exécution.

![Conteneurs Docker](docs/screenshots/04-docker-services.png)

### Axon Server

Tableau de bord Axon Server : `ebank-command-service` et `ebank-query-service` connectés au nœud `localhost`.

![Axon Server](docs/screenshots/05-axon-server.png)

## 5. Tests fonctionnels

Scénario exécuté via Swagger UI sur un même compte (`ef360831-…-86a93312c8f2`, devise EUR).
Paramètres des commandes passés en *query string*.

| # | Requête | Résultat obtenu |
|---|---|---|
| 1 | `POST /command/accounts/create` (1000 EUR) | HTTP 200, UUID du compte renvoyé |
| 2 | `GET /command/accounts/eventStore/{id}` | `AccountCreatedEvent`, `sequenceNumber` 0 |
| 3 | `GET /query/accounts/all` | Solde 1000, statut `CREATED` |
| 4 | `POST /command/accounts/changeStatus` (`ACTIVATED`) | HTTP 200 |
| 5 | `POST /command/accounts/credit` (100 EUR) | Solde **1100**, `ACTIVATED` |
| 6 | `POST /command/accounts/debit` (200 EUR) | Solde **900** |
| 7 | `GET /command/accounts/eventStore/{id}` | Historique complet des événements |
| 8 | `POST /command/accounts/changeStatus` (`SUSPENDED`) | Statut **`SUSPENDED`**, solde 900 |

Résultat : 1000 + 100 − 200 = **900 EUR**. Le modèle de lecture reflète chaque événement, ce qui
valide la chaîne commande → événement → projection. Les captures de chaque étape figurent ci-dessous.

## 6. Captures d'écran

### Création d'un compte

`POST /command/accounts/create?initialBalance=1000&currency=EUR` renvoie l'identifiant du compte.

![Création d'un compte](docs/screenshots/06-account-created.png)

### Event Store après création

Le flux du compte contient un `AccountCreatedEvent` avec le statut `CREATED`.

![Event Store après création](docs/screenshots/07-account-event-store.png)

### Projection côté lecture

`GET /query/accounts/all` : compte projeté avec un solde de 1000 et le statut `CREATED`.

![Projection côté lecture](docs/screenshots/08-query-account-created.png)

### Activation du compte

`POST /command/accounts/changeStatus` avec `status=ACTIVATED`.

![Activation du compte](docs/screenshots/09-account-activated.png)

### Crédit de 100 EUR

`POST /command/accounts/credit` avec `amount=100` : la commande est acceptée (HTTP 200).

![Crédit de 100 EUR](docs/screenshots/10-account-credit.png)

### Solde après crédit

Solde de 1100, statut `ACTIVATED`.

![Solde après crédit](docs/screenshots/11-account-balance-after-credit.png)

### Débit de 200 EUR

`POST /command/accounts/debit` avec `amount=200` : la commande est acceptée (HTTP 200).

![Débit de 200 EUR](docs/screenshots/12-account-debit.png)

### Solde après débit

Solde de 900.

![Solde après débit](docs/screenshots/13-account-balance-after-debit.png)

### Historique des événements

Flux d'événements du compte rejoué depuis l'Event Store.

![Historique des événements](docs/screenshots/14-account-event-history.png.png)

### Suspension du compte

`POST /command/accounts/changeStatus` avec `status=SUSPENDED`.

![Suspension](docs/screenshots/15-account-suspended.png)

### Compte suspendu côté lecture

Statut `SUSPENDED`, solde inchangé (900).

![Compte suspendu côté lecture](docs/screenshots/16-query-account-suspended.png)

## 7. Informations académiques

| | |
|---|---|
| **Projet** | BankAccount-Rafik |
| **Réalisé par** | Bouchra Rafik |
| **Encadré par** | M. Mohamed Youssfi |
| **Date** | Décembre 2026 |
