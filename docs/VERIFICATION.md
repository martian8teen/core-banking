# V6 packaging verification

Source basis: extracted the actual BTFD-V5-Microservices-Eclipse.zip. V5 is unchanged. This upgrade adds five runnable services and renames the existing core-banking module to account-service. Transaction, Deposit, Card and KYC are stateless workflow services, not independent persistence owners; Account retains authoritative payments/cards/journal and Customer retains KYC state. Ledger has an independent eventual-consistency projection. The real payment networks remain simulated.

Checked in packaging environment:
- Java 17 compiler parser: 107 Java main/test source files, syntax only (no dependency type resolution).
- Maven XML: 17 files (16 child modules and parent); YAML: 17 application/config files plus Compose; JSON: 5 files.
- All 15 service names and ports are unique; each Feign target corresponds to a module application name.
- Two Angular TypeScript sources transpiled for syntax only; Angular templates not compiled.
- Gateway routes, new endpoint wiring, startup script, fresh V6 database namespaces, Kafka topics and ZIP integrity inspected.

Not executed: dependency-aware Maven compilation or JUnit/Mockito tests, Angular build, Docker, database integration, Eureka discovery, HTTP requests or the PowerShell smoke test. Maven and Docker are unavailable in the packaging environment. Maven Central was unreachable. Run `mvn clean install` first on your machine. Then start infrastructure/services and execute `powershell -ExecutionPolicy Bypass -File scripts\smoke-test.ps1`.

Tests supplied: original risk, atomic posting/idempotency/outbox, approval, branch isolation, credit, settlement and Saga tests; additional transaction routing, cash mapping, card policy and ledger validation/deduplication unit tests. No runtime test-pass claim is made.

Production caveats: shared local demo secrets, loopback HTTP, single-node database/Kafka and single-instance Saga/outbox, no live bank network, no actual SMS/email, no automated DLT replay or operator reconciliation, no production credentials or regulatory certification. This is an educational project.
