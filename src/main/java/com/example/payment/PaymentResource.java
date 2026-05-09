package com.example.payment;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private final ProcessorCallbackService callbackService;

    public PaymentResource(ProcessorCallbackService callbackService) {
        this.callbackService = callbackService;
    }

    @POST
    @Path("/charge")
    public PaymentResult charge(ChargeRequest req) {
        // The current execution thread is a Jetty request worker drawn from
        // the 1024-thread "big pipe" pool (server.maxThreads in config.yml).

        // ANTI-PATTERN: synchronous handoff to the 50-thread "small pipe"
        // callback executor. The Jetty thread submits work and then blocks
        // on `future.get()` waiting for a callback worker to finish the
        // outbound HTTP call to the customer's processor.
        Future<String> authFuture =
                callbackService.authorizeAsync(req.customerId, req.amountCents);

        try {
            // ANTI-PATTERN: future.get() with NO timeout. The Jetty thread
            // will wait indefinitely. When the callback pool saturates from
            // a slow customer processor, Jetty threads pile up here in
            // WAITING state, eventually consuming the entire 1024-thread
            // pool and starving health checks. Hosts go unhealthy and the
            // outage cascades fleet-wide.
            String authToken = authFuture.get();
            return new PaymentResult(req.customerId, req.amountCents, authToken);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public static class ChargeRequest {
        public String customerId;
        public long amountCents;
    }

    public static class PaymentResult {
        public final String customerId;
        public final long amountCents;
        public final String authToken;

        public PaymentResult(String customerId, long amountCents, String authToken) {
            this.customerId = customerId;
            this.amountCents = amountCents;
            this.authToken = authToken;
        }
    }
}
