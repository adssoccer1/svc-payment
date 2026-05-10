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

    /**
     * Runs authorization on the callback executor. Callers should compose
     * asynchronously (e.g. {@link CompletableFuture#thenAccept}) so request
     * threads are not blocked waiting for this pool.
     */
    public CompletableFuture<String> authorizeAsync(String customerId, long amountCents) {
        return CompletableFuture.supplyAsync(() -> {
            // Stub: synchronous outbound HTTP call to a customer-supplied
            // processor URL; real code must enforce per-request timeouts.
            //
            //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
            //   return parseAuthToken(resp);
            return "auth_" + customerId + "_" + amountCents;
        }, executor);
    }
}
