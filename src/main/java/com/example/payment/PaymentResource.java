package com.example.payment;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private static final long AUTHORIZE_TIMEOUT_SEC = 5L;

    private final ProcessorCallbackService callbackService;

    public PaymentResource(ProcessorCallbackService callbackService) {
        this.callbackService = callbackService;
    }

    @POST
    @Path("/charge")
    public void charge(@Suspended AsyncResponse asyncResponse, ChargeRequest req) {
        Future<String> authFuture =
                callbackService.authorizeAsync(req.customerId, req.amountCents);

        CompletableFuture.runAsync(() -> {
            try {
                String authToken = authFuture.get(AUTHORIZE_TIMEOUT_SEC, TimeUnit.SECONDS);
                asyncResponse.resume(new PaymentResult(req.customerId, req.amountCents, authToken));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                asyncResponse.resume(new RuntimeException(e));
            } catch (TimeoutException e) {
                asyncResponse.resume(new WebApplicationException(
                        Response.status(504).entity("authorization timeout").build()));
            } catch (ExecutionException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                asyncResponse.resume(cause);
            }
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
