package com.example.payment;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private final ProcessorCallbackService callbackService;

    public PaymentResource(ProcessorCallbackService callbackService) {
        this.callbackService = callbackService;
    }

    @POST
    @Path("/charge")
    public void charge(@Suspended AsyncResponse asyncResponse, ChargeRequest req) {
        // Async handoff: the Jetty request thread schedules work on the callback
        // executor and returns immediately. Completion runs on the executor (or
        // CF default for follow-up stages depending on version); the request
        // thread is not stuck in WAITING on a saturated callback pool.
        CompletableFuture<String> authFuture =
                callbackService.authorizeAsync(req.customerId, req.amountCents);

        authFuture
                .thenAccept(
                        authToken ->
                                asyncResponse.resume(
                                        new PaymentResult(
                                                req.customerId, req.amountCents, authToken)))
                .exceptionally(
                        ex -> {
                            Throwable err = unwrapCompletionException(ex);
                            asyncResponse.resume(err);
                            return null;
                        });
    }

    private static Throwable unwrapCompletionException(Throwable ex) {
        if (ex instanceof CompletionException && ex.getCause() != null) {
            return ex.getCause();
        }
        return ex;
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
