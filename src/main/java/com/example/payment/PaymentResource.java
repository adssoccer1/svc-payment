package com.example.payment;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.WebApplicationException;

import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private final ProcessorCallbackService callbackService;
    private final long callbackTimeoutMs;

    public PaymentResource(ProcessorCallbackService callbackService, long callbackTimeoutMs) {
        this.callbackService = callbackService;
        this.callbackTimeoutMs = callbackTimeoutMs;
    }

    @POST
    @Path("/charge")
    public void charge(@Suspended AsyncResponse asyncResponse, ChargeRequest req) {
        // Async handoff: the Jetty request thread returns immediately; completion runs on the
        // callback executor (or timeout handling) without holding a request worker in WAITING.
        callbackService
                .authorizeAsync(req.customerId, req.amountCents)
                .orTimeout(callbackTimeoutMs, TimeUnit.MILLISECONDS)
                .thenAccept(
                        authToken ->
                                asyncResponse.resume(
                                        new PaymentResult(req.customerId, req.amountCents, authToken)))
                .exceptionally(
                        ex -> {
                            Throwable cause =
                                    ex instanceof CompletionException && ex.getCause() != null
                                            ? ex.getCause()
                                            : ex;
                            asyncResponse.resume(new WebApplicationException(cause));
                            return null;
                        });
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
