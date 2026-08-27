# E-Wallet Microservices — SAGA + Transactional Outbox

A payment-transfer platform with microservice architecture, each following
**domain-driven design** (`api` / `domain` / `application` / `infrastructure`), coordinated through a
**orchestration-based SAGA** implemented with the **transactional outbox pattern**
(Postgres → Debezium → Kafka Connect → Kafka), with **Redis** used for
consumer idempotency and a wallet-balance read cache.

```
user-service        (8081)  — user CRUD, owns user_db
wallet-service       (8082)  — wallet balances, SAGA participant (transfers + payments), owns wallet_db
transaction-service  (8083)  — internal transfer orchestration, SAGA initiator, owns transaction_db
payment-service      (8084)  — external payment gateway integration (deposits + withdrawals),
                                SAGA initiator (deposit) / initiator+participant (withdrawal), owns payment_db
```

Each service is an independent Maven project with its own database
(database-per-service), REST API, and Dockerfile.

**Runtime:** Java 21 (LTS) / Spring Boot 3.3. `spring.threads.virtual.enabled=true`
is set in every service's `application.yml`, so incoming HTTP requests and
`@KafkaListener` consumer threads run on virtual threads instead of a fixed
platform-thread pool — useful here since each saga step blocks on a JDBC call
(the pessimistic row lock) plus an outbox insert.

---

## 1. Why outbox + Debezium instead of publishing to Kafka directly?

If a service updates its database *and then* calls `kafkaTemplate.send(...)`,
those are two separate systems of record — a crash between the DB commit and
the Kafka publish (or vice versa) leaves them inconsistent, and there's no
cross-system 2‑phase commit available here.

The **outbox pattern** fixes this by writing the event into an `outbox_event`
table **in the same local DB transaction** as the business change (e.g. debit
the wallet + insert an outbox row = one atomic commit). **Debezium**, running
inside **Kafka Connect**, tails the Postgres write-ahead log (logical
replication) and republishes new outbox rows to Kafka — completely
decoupled from application code, so publishing can never "fail silently."

Debezium's `EventRouter` single-message-transform converts each outbox row
into a normal Kafka record:
- Kafka **topic** = `<aggregatetype column>.events` (`wallet.events`, `transaction.events`, `payment.events`)
- Kafka **key**   = `aggregateid` column (the saga's correlation id — `transactionId` or `paymentMethodId` — guarantees ordering per saga instance via partitioning)
- Kafka **header** `eventType` = the outbox `type` column
- Kafka **value**  = the outbox `payload` JSON column

## 2. SAGA flow (choreography, with compensation)

```
 Client
   │  POST /api/v1/transactions/transfer
   ▼
┌─────────────────────┐  outbox: TransferRequested   ┌───────────────────┐
│ transaction-service  │ ─────────────────────────────▶│   Kafka topic     │
│ status=STARTED       │                               │ transaction.events│
└─────────────────────┘                               └─────────┬─────────┘
                                                                  ▼
                                                        ┌───────────────────┐
                                                        │  wallet-service    │
                                                        │  debit source      │
                                                        └─────────┬─────────┘
                              ┌───────────────────────────────────┤
                              ▼ SourceDebited                     ▼ SourceDebitFailed
                     outbox → wallet.events              outbox → wallet.events
                              │                                    │
                              ▼                                    ▼
                 ┌─────────────────────┐                 ┌─────────────────────┐
                 │ transaction-service  │                 │ transaction-service  │
                 │ status=SOURCE_DEBITED│                 │ status=FAILED (end)  │
                 │ emit CreditRequested │                 └─────────────────────┘
                 └──────────┬──────────┘
                            ▼ (transaction.events)
                 ┌─────────────────────┐
                 │  wallet-service      │
                 │  credit destination  │
                 └──────────┬──────────┘
        ┌────────────────────┴────────────────────┐
        ▼ DestinationCredited                       ▼ DestinationCreditFailed
 outbox → wallet.events                     outbox → wallet.events
        │                                            │
        ▼                                            ▼
┌─────────────────────┐                    ┌────────────────────────────┐
│ transaction-service  │                    │ transaction-service         │
│ status=COMPLETED ✅  │                    │ status=COMPENSATING          │
└─────────────────────┘                    │ emit CompensateDebitRequested│
                                            └──────────────┬───────────────┘
                                                            ▼ (transaction.events)
                                                 ┌─────────────────────┐
                                                 │  wallet-service      │
                                                 │  refund source wallet│
                                                 └──────────┬──────────┘
                                                             ▼ DebitCompensated
                                                  outbox → wallet.events
                                                             ▼
                                                  ┌─────────────────────┐
                                                  │ transaction-service  │
                                                  │ status=COMPENSATED ❌│
                                                  └─────────────────────┘
```

Transaction state machine (`transaction-service/core/domain/TransactionStatus.java`):

```
STARTED ──SourceDebited──▶ SOURCE_DEBITED ──DestinationCredited──▶ COMPLETED
   │                            │
   └─SourceDebitFailed          └─DestinationCreditFailed
      ▼                            ▼
   FAILED                    COMPENSATING ──DebitCompensated──▶ COMPENSATED
```

Every consumer step is **idempotent**: each Kafka message is de-duplicated by
event id (or a derived key) against a Redis cache with a durable Postgres
`processed_event` fallback, before any business mutation happens — this
protects against Kafka's at-least-once delivery and consumer retries.

## 3. Payment SAGA flow (external deposits + withdrawals)

`payment-service` is the boundary between the internal ledger (wallet-service)
and the outside world (a `PaymentGatewayPort`, backed by `MockPaymentGatewayAdapter`
for this demo — swap in a real Stripe/VNPay/bank-payout adapter without
touching domain or application code). It handles two flows with very
different risk profiles, so they run as two different saga shapes:

**Deposit (top-up)** — money can only ever enter the system *after* the
external charge is already confirmed, so there is nothing to compensate:

```
Client → POST /api/v1/transactions/top-up
             │
             ▼
   ┌────────────────────┐                                ┌────────────────────┐   (in-process, synchronous)   ┌────────────────────┐
   │ trasaction-service │          TopUpRequested        │ payment-gateway    │─────────────────────────────▶ │   external gateway │
   │  status=STARTED    │ ─────────────────────────────▶ │  status=PENDING    │◀───────────────────────────── │  top-up confirmed  │
   └────────────────────┘  outbox → transaction.events   └──────────┬─────────┘    approved / declined        └──────────-─────────┘
                                                                    │
                                                     ┌──────────────┴───────────────┐
                                                     ▼ approved                     ▼ declined
                                                     │ TopUpApproved                │   TopUpFailed           
                                              outbox → payment.events           outbox → payment.events
                                                     │                              │
                                                     ▼                              ▼
                                           ┌─────────────────────┐         ┌─────────────────────┐
                                           │ transaction-service │         │ transaction-service │ 
                                           │status=SOURCE_DEBITED│         │status=FAILED (end)  │
                                           └──────────┬──────────┘         └──────────┬──────────┘
                                                      │
                                                outbox: TopUpCreditRequested
                                                      │ (transaction.events)
                                           ┌─────────────────────┐
                                           │   wallet-service    │
                                           │  credit destination │
                                           └──────────┬──────────┘
                                                      │
                                 ┌────────────────────┴────────────────────┐
                                ▼ TopUpCredited                            ▼ TopUpCreditFailed
                         outbox → wallet.events                     outbox → wallet.events
                                │                                            │
                                ▼                                            ▼
                    ┌─────────────────────┐                    
                    │ transaction-service │                   
                    │ status=COMPLETED ✅ │                        
                    └─────────────────────┘                    
                                                                    
  
  
  ```   

**Withdrawal (payout)** — funds must be reserved in the wallet *before*
payment-service ever talks to the external gateway, so a declined payout
needs a compensating refund — this is a full choreographed SAGA, structured
exactly like transaction-service's transfer SAGA:

```
Client → POST /api/v1/transactions/withdrawal
                 │  
                 ▼ 
      ┌───────────────────────┐                               ┌───────────────────────┐
      │ transaction-service   │    WithdrawalRequested        │     wallet-service    │
      │   status=STARTED      │ ─────────────────────────────▶│  reserve (debit) funds│
      └──────────┬────────────┘  outbox → transaction.events  └───────────┬───────────┘  
                                                                          │                                                                                                
                                                   ┌──────────────────────┴─────────────────────┐
                                                   ▼ WithdrawalDebited                          ▼ WithdrawalDebitFailed
                                                outbox → wallet.events                          outbox → wallet.events
                                                   │                                            │
                                                   ▼                                            ▼
                                       ┌──────────────────────┐                       ┌──────────────────────┐
                                       │ transaction-service  │                       │ transaction-service  │
                                       │ status=SOURCE_DEBITED│                       │ status=FAILED (end)  │
                                       └──────────────────────┘                       └──────────────────────┘
                                                   ▼ WithdrawalCreditRequested
                                                   outbox → transaction.events 
                                                   │
                                                   ▼ 
                                       ┌──────────────────────┐   (in-process, synchronous)   ┌────────────────────┐  
                                       │   payment-gateway    │─────────────────────────────▶ │   external gateway │
                                       │   credit external    │◀───────────────────────────── │  credit confirmed  │
                                       └──────────────────────┘      approved / declined      └────────────────────┘                      
                              ┌──────────────────────┴───────────────────┐
                              ▼ approved                                 ▼ declined
                             WithdrawalCredited                           WithdrawalCreditFailed          
                             outbox → payment.events                       outbox → payment.events
                              │                                          │ 
                              ▼                                          ▼
                   ┌──────────────────────┐                    ┌──────────────────────┐                    
                   │  transaction-service │                    │  transaction-service │                         
                   │  status=COMPLETED ✅ │                    │  status=COMPENSAING  │                  
                   └──────────────────────┘                    └──────────────────────┘                     
                                                                        ▼ WithdrawalCompensationRequested 
                                                                       outbox → (payment.events) 
                                                                        │ 
                                                                        ▼
                                                             ┌──────────────────────┐
                                                             │   wallet-service     │
                                                             │   refund wallet      │
                                                             └──────────┬───────────┘
                                                                        ▼ WithdrawalCompensated
                                                                        outbox → wallet.events
                                                                        │
                                                                        ▼
                                                             ┌──────────────────────┐
                                                             │ transaction-service  │
                                                             │ status=COMPENSATED ❌│
                                                             └──────────────────────┘
```

Payment state machine (`payment-service/domain/model/PaymentStatus.java`):

```
Deposit:    STARTED ──approved──▶ COMPLETED
            STARTED ──declined──▶ FAILED

Withdrawal: STARTED ──debited──▶ PROCESSING ──payout approved──▶ COMPLETED
            STARTED ──debit rejected──▶ FAILED
            PROCESSING ──payout declined──▶ COMPENSATING ──refunded──▶ COMPENSATED
```

`wallet-service`'s `PaymentSagaHandler` (consuming `payment.events`) is the
counterpart to its existing `WalletSagaHandler` (consuming
`transaction.events`) — same pessimistic-lock-then-mutate-then-publish shape,
just reacting to a different upstream bounded context. The two are kept as
separate classes/consumers rather than merged, since they react to different
topics and own different idempotency keyspaces.

`MockPaymentGatewayAdapter` declines deterministically — an amount whose
cents equal `.13`, or a withdrawal `destination` ending in `DECLINE` — so
both the deposit-`FAILED` and withdrawal-`COMPENSATED` paths can be
exercised on demand without any special configuration (mirrors this repo's
existing "transfer to a nonexistent wallet" trick for the transfer SAGA).

## 4. Domain-Driven Design tactical patterns

Each service's `domain` and `application` layers are modeled with DDD's
tactical building blocks rather than a plain "entity + service" split:

- **Value Objects** replace primitives wherever an identifier or amount
  has meaning of its own: `WalletId`, `UserId`, `TransactionId`,
  `PaymentId`, `Money`, `Email`. Each is immutable and self-validating
  (e.g. `Money` refuses a negative amount or a cross-currency `add()`;
  `Email` refuses a malformed address) - the invariant is enforced in
  exactly one place instead of re-checked (or forgotten) at every call
  site.
- **Aggregate Roots** (`Wallet`, `Transaction`, `Payment`, `User`, all
  extending a shared `AggregateRoot<ID>`) are the *only* way to mutate
  their own state - there are no public setters for balance/status.
  Every method either fully applies a business rule or throws; the
  aggregate can never be observed in a state its own invariants
  disallow. Each aggregate generates its own identity up front
  (`WalletId.generate()`, `PaymentId.generate()`, etc.) rather than
  waiting on a database-assigned key, specifically so a creation-time
  domain event (e.g. `TransactionStarted`, `PaymentInitiated`) can
  always carry a valid id.
- **Domain Events** are raised by aggregates as a side effect of
  enforcing their invariants (`WalletDebited`, `TransactionCompleted`,
  `UserRegistered`, ...) and collected on an internal list
  (`AggregateRoot.raise()` / `pullDomainEvents()`). The application
  service pulls and publishes them *after* a successful save - so an
  event can never be observed for a mutation that didn't actually
  commit. These are distinct from the **SAGA integration events**
  (`TransferRequested`, `SourceDebited`, ...): integration events carry
  cross-service correlation data (a `transactionId`) that an aggregate
  has no business knowing about, so the application service constructs
  those explicitly instead. Both kinds travel through the same
  transactional outbox.
- **Repositories** (`WalletRepository`, `TransactionRepository`,
  `UserRepository`) are interfaces *owned by the domain layer*, in the
  aggregate's own language (`findByIdForUpdate`, not
  `SELECT ... FOR UPDATE`) - the domain defines the contract,
  infrastructure supplies the JPA-backed implementation. They only ever
  load/save whole aggregates.
- **Bounded Contexts**: each microservice is a bounded context with its
  own model. `WalletId` and `UserId`, for instance, are defined
  separately in wallet-service, transaction-service, *and*
  payment-service - this is intentional, not duplication to clean up.
  Each context only ever holds an opaque reference (an id) to another
  context's aggregate, and never reaches across the service boundary to
  load it directly - payment-service, for example, never calls
  wallet-service's REST API to check a balance; it only ever emits an
  integration event and reacts to whatever wallet-service reports back.

## 5. Layer layout (per service)

Each service uses a **3-layer package structure**
(`domain / application / infrastructure`), with dependencies only ever
pointing inward. Within that structure, `domain` and `application` are
built from the DDD building blocks above rather than anemic data
classes plus procedural services.

```
com.ewallet.<service>/
├── domain/                        — innermost: zero framework deps
│   ├── model/                       Aggregate Roots, Entities, Value Objects, enums, AggregateRoot base class
│   ├── event/                       Domain events (raised by aggregates) + SAGA integration events + DomainEventPublisher contract
│   ├── repository/                  Repository interfaces, in the aggregate's own language
│   └── exception/                   domain invariant violations (InsufficientBalanceException, ...)
│
├── application/                   — depends only on domain
│   ├── port/in/                     inbound boundaries - one interface per use case
│   ├── port/out/                    outbound boundaries that aren't repositories/events (IdempotencyPort)
│   └── usecase/                     thin Application Services: translate primitives -> Value Objects,
│                                     delegate all business rules to the aggregate, persist, publish events
│
├── api/                           — REST controllers + DTOs (primitives only - VOs never cross the wire)
│   ├── controllers                  
│   ├── dto                          
│   └── exception   
└── infrastructure/                — outermost: everything that talks to the outside world, plus wiring
    ├── messaging/
    │   ├── kafka/                     @KafkaListener consumers, translate Kafka messages into port/in calls
    │   └── outbox/                    outbox JPA entity + DomainEventPublisher implementation
    ├── persistence/                  JPA entities (flat, primitive columns) + repository implementations
    │                                  - the ONLY place Value Objects <-> primitives get translated for storage
    ├── redis/                        idempotency cache + balance cache
    └── config/                       Spring @Configuration - wires use-case beans to their implementations, owns @Transactional boundaries
```

(`*ServiceApplication.java`, the Spring Boot entrypoint, stays at the package
root so `@SpringBootApplication`'s default component scan covers every
layer beneath it without extra configuration.)

The only pragmatic exception to "domain/application have zero framework
imports" is `@Transactional`, applied on thin Spring-aware subclasses in
`infrastructure/config/BeanConfig.java` so that "mutate the aggregate +
write outbox row(s) + write idempotency row" commits as a single local
transaction - the load-bearing guarantee the whole outbox pattern
depends on.

## 6. Running the demo

```bash
docker compose up -d --build
./services/kafka-connect/register-connectors.sh   # registers the 3 Debezium connectors
chmod +x ./services/kafka-connect/register-connectors.sh
./services/kafka-connect/register-connectors.sh
```

Create a user, two wallets, top one up, then transfer:

```bash
# user
curl -s -X POST localhost:8081/api/v1/users \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Alice","email":"alice@example.com"}' | tee /tmp/alice.json

USER_ID=$(jq -r .id /tmp/alice.json)

# two wallets
curl -s -X POST localhost:8082/api/v1/wallets -H 'Content-Type: application/json' \
  -d "{\"userId\":\"$USER_ID\",\"currency\":\"VND\"}" | tee /tmp/w1.json
curl -s -X POST localhost:8082/api/v1/wallets -H 'Content-Type: application/json' \
  -d "{\"userId\":\"$USER_ID\",\"currency\":\"VND\"}" | tee /tmp/w2.json

W1=$(jq -r .id /tmp/w1.json); W2=$(jq -r .id /tmp/w2.json)

# top up wallet 1
curl -s -X POST localhost:8082/api/v1/wallets/$W1/topup \
  -H 'Content-Type: application/json' -d '{"amount": 100000}'

# transfer 25,000 from wallet 1 to wallet 2
curl -s -X POST localhost:8083/api/v1/transactions/transfer \
  -H 'Content-Type: application/json' \
  -d "{\"fromWalletId\":\"$W1\",\"toWalletId\":\"$W2\",\"amount\":25000}" | tee /tmp/txn.json

TXN=$(jq -r .id /tmp/txn.json)

# poll until COMPLETED
watch -n1 "curl -s localhost:8083/api/v1/transactions/$TXN | jq"
```

To see the compensating path, transfer to a `toWalletId` that doesn't exist —
`wallet-service` emits `DestinationCreditFailed`, `transaction-service`
emits `CompensateDebitRequested`, and the source wallet is refunded; the
transaction ends as `COMPENSATED`.

**External deposit (top-up via payment-service)** — synchronous, resolves immediately:

```bash
curl -s -X POST localhost:8084/api/v1/payments/deposits \
  -H 'Content-Type: application/json' \
  -d "{\"walletId\":\"$W1\",\"userId\":\"$USER_ID\",\"amount\":50000,\"currency\":\"VND\",\"method\":\"CARD\"}" | jq
# status: COMPLETED, wallet balance credited once the payment.events message lands

# force a decline (magic 0.13 cents amount) to see status FAILED, no wallet impact:
curl -s -X POST localhost:8084/api/v1/payments/deposits \
  -H 'Content-Type: application/json' \
  -d "{\"walletId\":\"$W1\",\"userId\":\"$USER_ID\",\"amount\":10000.13,\"currency\":\"VND\",\"method\":\"CARD\"}" | jq
```

**External withdrawal (payout via payment-service)** — async, poll for the outcome:

```bash
curl -s -X POST localhost:8084/api/v1/payments/withdrawals \
  -H 'Content-Type: application/json' \
  -d "{\"walletId\":\"$W1\",\"userId\":\"$USER_ID\",\"amount\":20000,\"currency\":\"VND\",\"method\":\"BANK_TRANSFER\",\"destination\":\"VCB-0123456789\"}" | tee /tmp/pay.json

PAY=$(jq -r .id /tmp/pay.json)
watch -n1 "curl -s localhost:8084/api/v1/payments/$PAY | jq"   # STARTED -> PROCESSING -> COMPLETED
```

To see the withdrawal's compensating path, set `"destination":"VCB-0123456789-DECLINE"` —
wallet-service debits the wallet, payment-service's mocked payout gateway
declines, `WithdrawalCompensationRequested` refunds the wallet, and the
payment ends as `COMPENSATED`.

Inspect the raw CDC stream directly:
```bash
docker exec -it kafka kafka-console-consumer --bootstrap-server localhost:9092 \
  --topic wallet.events --from-beginning --property print.headers=true
```

## 7. Notes / what a production version would add

- A schema registry (Avro/Protobuf) instead of hand-rolled JSON + `eventType` header sniffing.
- A dead-letter topic + `DefaultErrorHandler` on the Kafka listener container factories (consumers currently rethrow on failure, relying on Kafka's default retry/redelivery).
- A saga **timeout/reaper** job in transaction-service and payment-service to detect and compensate transactions/payments stuck mid-flight (e.g. `STARTED`/`SOURCE_DEBITED`, or a withdrawal stuck in `PROCESSING`) beyond an SLA (e.g. a downstream service was down).
- mTLS/ACLs on Kafka, connector credentials via a secrets manager instead of plaintext connector JSON.
- `user-service` involvement in the saga itself (e.g. an authorization/fraud-check step) — kept out of the money-movement saga here to keep the demo focused.
- `payment-service`'s `MockPaymentGatewayAdapter` swapped for a real provider integration (webhooks for async gateway confirmation rather than a synchronous call, provider-specific idempotency keys, PCI-scope isolation for card data).
- `api-gateway`, `auth-service`, `notification-service`, and `audit-service` are currently placeholder Spring Boot apps in `services/` (entrypoint + config only) - natural next additions: a gateway to unify the four public ports behind one host, JWT-based auth shared across services, and an audit-service that just fans in every `*.events` topic for a durable event log.
