# BTFD V6 — Banking Transaction and Fraud Detection System

A local learning project for an **internal, employee-facing core banking platform**, upgraded from the V5 source. User Service means bank employee login and roles; Customer Service means bank customers and KYC. All sample identities and credentials are fictional. No real bank, NPCI, card network or merchant gateway is connected.

## Architecture and port map

| Maven module | Port | Responsibility |
|---|---:|---|
| discovery-server | 8761 | Eureka registry |
| config-server | 8888 | Native Spring Cloud Config, opt-in business policies |
| api-gateway | 8180 | Spring Cloud Gateway, Eureka routing, JWT verification |
| user-service | 8181 | JPA/Hibernate-backed employee credentials, BCrypt, JWT |
| account-service | 8182 | Authoritative accounts, card limits, posting, transaction state, audit, journal, outbox |
| customer-service | 8183 | Customer registration and authoritative KYC status |
| fraud-service | 8184 | Risk rules and Redis result cache |
| payment-integration-service | 8185 | Channel strategies, Feign, persisted Saga orchestration |
| notification-service | 8186 | Kafka consumer, durable notification inbox, retries and DLT |
| settlement-service | 8187 | Simulated settlement reserve, confirm and cancel |
| transaction-service | 8188 | Transaction requests, approval/review orchestration and history API |
| deposit-service | 8189 | Dedicated cash deposit/withdrawal API and request mapping |
| kyc-service | 8190 | Dedicated customer verification workflow API |
| card-service | 8191 | Demo card issuance policy and card listing API |
| ledger-service | 8192 | Kafka-driven, branch-scoped journal projection and reporting |
| banking-common | — | Shared DTOs, security helpers (library, not service) |
| user-portal | 4200 | Angular employee portal |

Twelve business services and three infrastructure services, 15 runnable applications. The four new workflow services (Transaction, Deposit, KYC, Card) are stateless and use OpenFeign; they intentionally do not duplicate authoritative financial or customer state. Transaction Service routes branch/external requests and decisions to Account Service, which owns the durable payment state machine, fraud gate, account/card balances and journal. Customer Service owns KYC state; KYC Service owns the verification API workflow. Card Service owns issuance policy, not the authoritative card balance table. Ledger Service owns its separate asynchronous read model, not financial posting. This is a pragmatic learning architecture, not twelve independently owned databases. There are seven persistent databases plus Redis. V5 remains unchanged; V6 has fresh DB, Docker volume and Kafka topic names. No data migration is provided.

```mermaid
flowchart TD
    UI[Angular employee portal] --> GW[API Gateway]
    SIM[UPI / Card / ATM simulator] --> GW
    GW --> U[User Service]
    GW --> C[Customer Service]
    GW --> T[Transaction Service]
    GW --> D[Deposit Service]
    D -->|Feign| T
    GW --> X[KYC Service]
    X -->|Feign| C
    GW --> CARD[Card Service]
    CARD -->|Feign| B[Account Service]
    GW --> B
    T -->|Feign| B
    GW --> P[Payment Integration / Saga]
    P -->|OpenFeign reserve / confirm / cancel| S[Settlement Service]
    P -->|OpenFeign submit| T
    B -->|OpenFeign KYC lookup| C
    B -->|OpenFeign risk evaluation| F[Fraud Service]
    F --> R[(Redis cache)]
    B --> DB[(Core DB: balances + journal + outbox)]
    DB -->|Scheduled outbox publisher| K[Kafka]
    K --> N[Notification Service]
    K --> L[Ledger Service]
    L --> LD[(Ledger projection DB)]
    N --> ND[(Notification DB)]
```

## 1. Requirements

Java 17, Maven 3.9+, Eclipse with Maven integration, Docker Desktop (Kafka, Redis, optional MySQL), Node.js 20 or 22 and npm. Build uses Spring Boot 3.4.12 / Spring Cloud 2024.0.3, the matching release train, Angular 18.2.14, Spring Kafka, Spring Data JPA, Redis and JDBC. These pinned versions are for the learning project, not a guarantee of current security support. Internet access to Maven Central, npm and container registries is required on first setup.

Stop earlier BTFD instances if they use ports 8761, 8888, 8180–8192 or 4200. Docker ports 3310, 6381 and 29092 are also needed. Extract the ZIP to a new folder, e.g. `C:\projects\BTFD-V6-Microservices`.

## 2. Start infrastructure (Windows CMD)

```cmd
cd /d C:\projects\BTFD-V6-Microservices
docker compose up -d
docker compose ps
```

MySQL 3310, Redis 6381, Kafka 29092 (KRaft, no ZooKeeper), named persistent volumes. If using default H2, `docker compose up -d redis kafka` is sufficient. All services are loopback-only, not production networking. MySQL initialization creates seven independent databases: btfd_v6_users, btfd_v6_customers, btfd_v6_core, btfd_v6_saga, btfd_v6_settlement, btfd_v6_notifications, btfd_v6_ledger. Separate logical schemas are on one demo MySQL server; production credentials/permissions should be scoped per service. MySQL demo login: btfd / btfd-local-demo. Never reuse the demo passwords outside your machine.

```cmd
mvn clean install
```

This builds all Maven modules and runs tests. Fix any errors before startup. The ZIP was statically checked; full Maven build not executed in the packaging environment. See `docs/VERIFICATION.md`.

## 3. Import and run with Eclipse

File → Import → Maven → Existing Maven Projects → select the extracted root → select all modules → Finish. Run each main class as Java Application in the order below. Do not run banking-common (library).

1. DiscoveryApplication (8761): open http://localhost:8761.
2. ConfigApplication (8888, optional unless using cloudconfig).
3. UserApplication (8181), CustomerApplication (8183), FraudApplication (8184), SettlementApplication (8187), NotificationApplication (8186).
4. AccountApplication (8182).
5. TransactionApplication (8188), DepositApplication (8189), KycApplication (8190), CardApplication (8191), LedgerApplication (8192).
6. PaymentApplication (8185).
7. GatewayApplication (8180).

Wait until services are registered UP in Eureka and the gateway registry cache refreshes. The first few requests can fail if discovery is not ready. `start-backend.cmd` is an alternative that builds and starts all services with default H2; run it only after Docker infrastructure is ready. Default H2 databases persist under each application's working directory `data/`.

### Use MySQL instead of H2

Before first startup of a data-owning service, open Eclipse Run Configurations → Arguments → VM arguments and enter:

```text
-Dspring.profiles.active=mysql
```

Apply to User, Customer, Account, Payment Integration, Settlement, Notification and Ledger services. Transaction, Deposit, Card and KYC are stateless; no database profile required. Start with a fresh MySQL volume; init scripts run only on initial creation. To also use Config Server for Account and Fraud, use `-Dspring.profiles.active=mysql,cloudconfig` (Account) or `-Dspring.profiles.active=cloudconfig` (Fraud). Config Server's local repo is packaged in config-server/src/main/resources/config-repo; edit policy values, rebuild/restart Config Server and restart the clients. No dynamic refresh or secret management is implemented. Local env vars can also configure defaults when cloudconfig is not used.

## 4. Start Angular

```cmd
cd user-portal
npm install
npm start
```

Open http://localhost:4200. The portal calls only the gateway on 8180. User Service login remains for authorized **bank employees**, not customers. Demo users:

| Username | Role | Branch |
|---|---|---|
| teller | TELLER | BR001 |
| manager | MANAGER | BR001 |
| manager2 | MANAGER | BR001 |
| fraud | FRAUD_ANALYST | HO001 |
| auditor | AUDITOR | HO001 |
| teller2 | TELLER | BR002 |

All demo passwords: `Demo@12345`. Seed users persist in the User DB. Demo customer accounts: ACC1001 (100000), ACC1002 (20000), ACC2001 (15000). Demo card IDs DEBIT1001 / CREDIT1001; credit limit 100000. These are dummy identifiers, not real card numbers.

## 5. End-to-end test using Postman

Import `postman/BTFD-V6.postman_collection.json`. Run login requests first to store tokens. All employee APIs and external simulator APIs use `http://127.0.0.1:8180`. Internal endpoints are not routed via the gateway. Example:

`POST /api/auth/login` with `{"username":"teller","password":"Demo@12345"}`. Use returned `accessToken` as Bearer token.

`POST /simulator/UPI` with header `X-Simulator-Key: local-demo-simulator-secret-change-me` and JSON:

```json
{"reference":"UPI-V6-001","accountNumber":"ACC1001","amount":5000,"recognizedDevice":true,"newBeneficiary":false,"unusualLocation":false}
```

Expected for a fresh demo database and healthy dependencies: core `status=POSTED`, `sagaState=COMPLETED`, ACC1001 balance 95000. Repeat the identical request: no second debit. Reuse reference with changed amount: HTTP 409. For a blocked transaction use a fresh reference and set newBeneficiary/unusualLocation true and recognizedDevice false. Expected `BLOCKED`, `COMPENSATED`, balance unchanged. Call `GET /simulator/status/{reference}` using the simulator key after any timeout. Never generate a replacement reference for an ambiguous result.

Branch transactions retain the V4 maker-checker and fraud review workflow. Login as teller, register customer, login manager and verify KYC, login teller to create account, deposit, transfer or withdraw. Manager must be distinct from transaction maker for restricted transactions. The demo approval threshold is 50000. For card payments include cardId and use channel DEBIT_CARD or CREDIT_CARD; for credit, used credit rises, not a savings account debit. NEFT, RTGS, IMPS, ATM and UPI are simplified external debit simulations, not complete interbank rails.

## 6. Distributed patterns with real code

### OpenFeign / Eureka
- Gateway routes `/api/transactions` to Transaction Service, `/api/deposits` and `/api/withdrawals` to Deposit Service, `/api/kyc` to KYC Service, `/api/cards` to Card Service, and `/api/ledger` to Ledger Service. Existing immediate journal endpoint remains on Account Service.
- Deposit calls Transaction, Transaction calls Account, Card calls Account and KYC calls Customer. Employee JWTs are forwarded and validated again; Account and Customer repeat authorization and branch checks. Payment Integration calls Transaction with internal secret, then Transaction calls Account with the same credential. The new stateless Feign clients use bounded timeouts and no automatic retries; payment/Account clients retain circuit breakers.
- Core `CustomerClient` validates customer and KYC before opening an account; no shared customer table.
- Core `FraudFeignClient` evaluates the payment risk before financial posting. `FraudClient` fails closed on missing/error response; no fallback approval.
- Payment `CorePaymentClient` now calls Transaction Service, and `SettlementClient` calls Settlement Service by name. Feign circuit breakers and bounded timeouts are configured using Resilience4j. Service requests carry a demo internal secret. No automatic Feign payment retry; the durable Saga controls retries using the same reference.

### Kafka transactional outbox
`PaymentService` inserts an outbox event in the same DB transaction as its payment status and ledger changes. `OutboxPublisher` reads committed events and sends keyed JSON to `btfd.v6.banking-events` (3 partitions). It marks published after broker acknowledgment. A crash between send and mark may redeliver; Notification Service inserts by unique event ID, making repeated delivery harmless. It retries failures three times then routes to `btfd.v6.banking-events.DLT`. Notification records are local demo records, not real SMS/email. This is at-least-once, not end-to-end exactly-once. Outbox worker is single-instance demo and events are not an ordered state projection. Ledger Service consumes POSTED events in its independent consumer group, validates journal balance, saves journal lines transactionally, and deduplicates by reference. It uses a separate DLT `btfd.v6.ledger.DLT`. The projection can lag; `/api/ledger/{reference}` may return 404 until Kafka delivery. `/api/transactions/{reference}/ledger` reads the authoritative journal immediately. Kafka topics are created by Notification and Ledger Services. Start it before testing.

Inspect Kafka:

```cmd
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic btfd.v6.banking-events --from-beginning
```

Login auditor and open `GET /api/notifications` or Kafka notifications in Angular. Use Ctrl+C to stop console consumer.

### Redis
`RiskCache` uses StringRedisTemplate, JSON and 30-second TTL. Key includes all rule inputs (including fresh DB velocity count) and policy threshold/version. If Redis is unavailable, deterministic risk calculation runs directly. No account balance, credentials or payment outcome is cached. This is not a Redis-based velocity counter; the authoritative count remains in Core DB. Inspect with:

```cmd
docker compose exec redis redis-cli --scan --pattern "btfd:v6:risk:*"
```

### Persisted orchestrated Saga
`PaymentSaga` persists the normalized command before remote work. Each participant supports idempotent references. It reserves a **simulated settlement record**, then calls core payment submission. For `POSTED`, it confirms settlement; for `BLOCKED` / `REJECTED`, it cancels the reservation (compensation). For `FRAUD_REVIEW`, it waits, polling by resubmitting the same idempotent command. If an HTTP outcome is ambiguous, it never cancels on timeout, but retries the same reference every 5 seconds. If the core has posted, settlement confirm is retried, not financial reversal. A definite core 400/404/409 moves an initial reserved saga to MANUAL_REVIEW (reservation retained for investigation). No resolution UI is provided; inspect persisted saga/settlement and core records before designing a safe operator action. This Saga is deliberately not a cross-database account-to-account transfer; internal transfer debit/credit/journal are atomic inside core. It runs one orchestrator instance; multiple instances would require distributed claim/lease and state versioning. Reservation is a simulated record, not an actual funds hold.

```text
NEW -> RESERVED -> POSTED -> CONFIRM_PENDING -> COMPLETED
                -> BLOCKED / REJECTED -> CANCEL_PENDING -> COMPENSATED
                -> WAITING_CORE -> retry after review
                -> MANUAL_REVIEW (explicit invalid/conflicting command)
```

### Security and data
Gateway validates employee JWT and routes known paths; each employee-facing downstream service validates JWT again and enforces RBAC and branch restrictions. Demo network endpoints use separate header credentials. The Angular portal does not grant security permissions; backend checks do. No public production deployment, TLS/mTLS, MFA, real payment credentials, customer login or production network access is provided. Shared HMAC and shared internal secrets are local-only choices; production requires key rotation, asymmetric identity, scoped service authorization, secure secret management and network controls.

## 7. Tests and troubleshooting

- `mvn clean verify`: all Java tests, including fraud rules, atomic transfer/idempotency/outbox, maker-checker, branch isolation, Saga compensation/ambiguous retry/review and settlement idempotency. Included but not executed here.
- `powershell -ExecutionPolicy Bypass -File scripts\smoke-test.ps1` after all services register: creates isolated test customer/account, verifies balances, approvals, card, compensation, immediate journal, Kafka notifications, async ledger projection and the dedicated cash withdrawal endpoint. Included but not executed here.
- `cd user-portal && npm run build`: Angular compilation on your machine.
- If 503, check Eureka UP, dependency health and Feign logs. Circuit breaker may need recovery after a stopped dependency starts. If fraud health DOWN, check Redis. For Saga pending, inspect exact reference and retry status, not a new payment.
- If Docker port conflict: stop earlier containers or change both port and corresponding service settings. Do not delete volumes unless you intend to lose test data.
- For monitoring, health endpoints are enabled; a full Prometheus/Grafana/Zipkin/CI-CD setup is not bundled. Real SMS/email, bank networks, loan interest, production deployment, multi-instance Saga coordination, operator reconciliation and production-grade ledger accounting remain future work.

Read `docs/API.md` and `docs/VERIFICATION.md`. Use only synthetic data and describe implemented learning-project work accurately in interviews.
