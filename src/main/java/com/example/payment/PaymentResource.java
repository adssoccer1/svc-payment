package com.example.payment;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import java.util.concurrent.TimeUnit;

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
        callbackService
                .authorizeAsync(req.customerId, req.amountCents)
                .orTimeout(callbackService.getAuthorizeTimeoutMs(), TimeUnit.MILLISECONDS)
                .whenComplete(
                        (authToken, error) -> {
                            if (error != null) {
                                asyncResponse.resume(error);
                            } else {
                                asyncResponse.resume(
                                        new PaymentResult(req.customerId, req.amountCents, authToken));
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
