package com.example.payment;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcessorCallbackService {

    private final ExecutorService executor;

    // Stub: in real code, a Dropwizard-managed Apache HttpClient configured
    // against the customer's processor URL.
    // private final HttpClient httpClient;

    public ProcessorCallbackService(int threadPoolSize) {
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
    }

    public CompletableFuture<String> authorizeAsync(String customerId, long amountCents) {
        return CompletableFuture.supplyAsync(
                () -> {
                    //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
                    //   return parseAuthToken(resp);
                    return "auth_" + customerId + "_" + amountCents;
                },
                executor);
    }
}
