package com.example.payment;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ProcessorCallbackService {

    /**
     * Per-call outbound timeout aligned with {@code processorCallback.timeoutMs} default (15s).
     */
    private static final long AUTHORIZE_TIMEOUT_MS = 15_000L;

    private final ExecutorService executor;

    // Stub: in real code, a Dropwizard-managed Apache HttpClient configured
    // against the customer's processor URL.
    // private final HttpClient httpClient;

    public ProcessorCallbackService(int threadPoolSize) {
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
    }

    public CompletableFuture<String> authorizeAsync(String customerId, long amountCents) {
        return CompletableFuture
                .supplyAsync(() -> {
                    //
                    //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
                    //   return parseAuthToken(resp);
                    return "auth_" + customerId + "_" + amountCents;
                }, executor)
                .orTimeout(AUTHORIZE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    }
}
