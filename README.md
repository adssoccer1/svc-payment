# svc-payment

Sample Dropwizard payment service. **Contains a planted thread pool exhaustion bug** matching PIR `2024-03-17-thread-pool-exhaustion`.

## Bug

Two mismatched thread pools with a synchronous blocking handoff between them — the "big pipe / small pipe" anti-pattern:

- **Big pipe**: Jetty request pool (`server.maxThreads: 1024` in `config.yml`)
- **Small pipe**: outbound processor callback executor (`processorCallback.threadPoolSize: 50`, ratio 20:1)

In `PaymentResource.charge()`, the Jetty request thread submits work to the small callback executor and calls **`future.get()` with no timeout**. When a customer's processor URL slows down, the 50-thread callback pool saturates; Jetty threads pile up blocked on `future.get()` in WAITING state; eventually all 1024 Jetty threads are tied up; health checks can't get a thread; hosts go unhealthy and the service cascades.

The unifying anti-pattern: **thread pool exhaustion** caused by **synchronous blocking** (`future.get` without timeout) across a producer/consumer pool size mismatch.

## Files of interest

| File | Role |
| --- | --- |
| `config.yml` | Mismatched pool sizes (1024 vs 50) |
| `src/main/java/com/example/payment/PaymentConfiguration.java` | Dropwizard config class declaring both pool sizes |
| `src/main/java/com/example/payment/PaymentResource.java` | JAX-RS resource — site of the synchronous `future.get()` blocking call |
| `src/main/java/com/example/payment/ProcessorCallbackService.java` | Owns the 50-thread executor that backs the callback pool |

## Expected orchestrator behavior

`HIGH_CONFIDENCE_MATCH` → spawn Cloud Agent → open draft remediation PR.
