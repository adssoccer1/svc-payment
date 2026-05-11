package com.example.payment;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ProcessorCallbackService {

    private final ExecutorService executor;
    private final long timeoutMs;

    // Stub: in real code, a Dropwizard-managed Apache HttpClient configured
    // against the customer's processor URL.
    // private final HttpClient httpClient;

    public ProcessorCallbackService(int threadPoolSize, long timeoutMs) {
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
        this.timeoutMs = timeoutMs;
    }

    public CompletableFuture<String> authorizeAsync(String customerId, long amountCents) {
        return CompletableFuture
                .supplyAsync(
                        () -> {
                            // Stub: synchronous outbound HTTP to customer processor.
                            //
                            //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
                            //   return parseAuthToken(resp);
                            return "auth_" + customerId + "_" + amountCents;
                        },
                        executor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS);
    }
}
