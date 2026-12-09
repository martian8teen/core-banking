# API endpoints

User Service issues employee JWTs through Gateway on port 8180. Both gateway and downstream services validate them. All request bodies JSON. Public means local demo access only. API response codes: 200 successful request, 400 invalid payload, 401 invalid/missing credential (missing mandatory service header may yield 400), 403 forbidden role/branch, 404 unknown record, 409 duplicate/conflict, 503 unavailable dependency/unknown result. Business rejection may return HTTP 200 with a terminal status.

| Method | Path | Role or credential |
|---|---|---|
| POST | :8180/api/auth/login | local employee credentials |
| GET | :8180/api/customers | teller, manager, auditor |
| POST | :8180/api/customers | teller, manager |
| POST | :8180/api/kyc/{id}/verify (legacy /api/customers/{id}/verify supported) | manager |
| GET | :8180/api/kyc/{id} | teller, manager, auditor |
| GET | :8180/api/accounts | teller, manager, auditor |
| POST | :8180/api/accounts | teller, manager |
| GET | :8180/api/cards | teller, manager, auditor |
| POST | :8180/api/cards | manager |
| POST | :8180/api/transactions | teller, manager |
| POST | :8180/api/deposits | teller, manager |
| POST | :8180/api/withdrawals | teller, manager |
| GET | :8180/api/transactions | teller, manager, fraud analyst, auditor |
| GET | :8180/api/transactions/{reference} | same roles |
| POST | :8180/api/transactions/{reference}/approval | different manager, same branch |
| POST | :8180/api/transactions/{reference}/fraud-review | fraud analyst |
| GET | :8180/api/transactions/{reference}/ledger | teller, manager, auditor |
| GET | :8180/api/ledger/{reference} | teller, manager, auditor; eventual projection |
| GET | :8180/api/ledger | teller, manager, auditor; projection report |
| GET | :8180/api/audit | auditor |
| POST | :8182/internal/payments | X-Internal-Secret, transaction service only |
| GET | :8182/internal/payments/{reference} | X-Internal-Secret |
| POST | :8184/internal/fraud/evaluate | X-Internal-Secret |
| POST | :8180/simulator/{channel} | X-Simulator-Key |
| GET | :8180/simulator/status/{reference} | X-Simulator-Key |
| GET | all service ports /actuator/health | local health check |

Example payloads:

- Customer: `{"id":"CUST010","fullName":"Demo Person"}`
- Verify KYC: no body necessary.
- Account: `{"id":"ACC1010","customerId":"CUST010","type":"SAVINGS"}`
- Card: `{"id":"DEMOCC10","accountNumber":"ACC1010","type":"CREDIT","creditLimit":50000}`
- Decision: `{"approve":true}`
- Branch deposit to `/api/deposits`: `{"reference":"DEP10","accountNumber":"ACC1010","amount":1000}`
- Branch withdrawal: same contract to `/api/withdrawals`, fresh reference.

Payment states: READY is transient in the same transaction; PENDING_APPROVAL and FRAUD_REVIEW require action; POSTED, REJECTED, BLOCKED are terminal. A successful fraud review may transition to PENDING_APPROVAL. Duplicate reference with identical payload and actor returns existing state. Different payload or actor returns conflict. Financial rejection reasons are in the audit log; fraud reason codes are in payment responses. Only use fictional data.

## V6 endpoints and Saga state

- `POST :8188/internal/payments` and `GET :8188/internal/payments/{reference}` (internal secret): Payment Integration calls Transaction Service; it delegates authoritative posting/status to Account Service.
- Ledger projection receives posted journal lines via Kafka; not a source of truth. For immediate authoritative journal, use `/api/transactions/{reference}/ledger`.

- `GET :8180/api/notifications` (auditor JWT): last 100 event-derived notification records.
- `GET :8183/internal/customers/{id}` (internal secret): customer/KYC lookup for core service.
- `POST :8187/internal/settlement/reserve`, `POST :8187/internal/settlement/{reference}/confirm`, `POST :8187/internal/settlement/{reference}/cancel` (internal secret): simulated settlement participant. Never expose these via the gateway.
- Simulator response contains both `status` (core outcome) and `sagaState` (orchestration outcome). `PENDING` means the core result is not yet known. `POSTED` with `CONFIRM_PENDING` means local money movement is complete but simulated settlement confirmation is outstanding. Retry the same reference or query status; never create a new reference for an ambiguous result.
- `MANUAL_REVIEW` means an explicit core client error needs investigation; no automatic compensation is performed because the reference may collide with another operation. No operator resolution API is provided in this demo.
