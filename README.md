# svc-payment

Sample Spring Boot payment service. **Contains a planted bug** matching PIR `2024-03-17-thread-pool-exhaustion`.

## Bug

`PaymentService.java` constructs HikariCP with `maximumPoolSize=10` and no `connectionTimeout` override, while making a synchronous downstream HTTP call (`ProcessorClient.authorizeBlocking`) inside a connection-holding `try-with-resources` block. Under load, all 10 connections get held by stalled processor calls and the pool starves.

The same misconfiguration is reflected in `src/main/resources/application.yml`.

## Expected orchestrator behavior

`HIGH_CONFIDENCE_MATCH` → spawn Cloud Agent → open draft remediation PR.
