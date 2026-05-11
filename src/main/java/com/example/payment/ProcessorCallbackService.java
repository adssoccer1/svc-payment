package com.example.payment;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcessorCallbackService {

    private final ExecutorService executor;
    private final long authorizeTimeoutMs;

    // Stub: in real code, a Dropwizard-managed Apache HttpClient configured
    // against the customer's processor URL.
    // private final HttpClient httpClient;

    public ProcessorCallbackService(int threadPoolSize, long authorizeTimeoutMs) {
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
        this.authorizeTimeoutMs = authorizeTimeoutMs;
    }

    public long getAuthorizeTimeoutMs() {
        return authorizeTimeoutMs;
    }

    public CompletableFuture<String> authorizeAsync(String customerId, long amountCents) {
        return CompletableFuture.supplyAsync(
                () -> {
                    // Stub: synchronous outbound HTTP call to customer processor.
                    //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
                    //   return parseAuthToken(resp);
                    return "auth_" + customerId + "_" + amountCents;
                },
                executor);
    }
}
