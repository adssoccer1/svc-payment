package com.example.payment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ProcessorCallbackService {

    // ANTI-PATTERN: fixed-size 50-thread executor (the "small pipe"). When
    // a customer's processor URL is slow, all 50 threads sit blocked on
    // the outbound HTTP call below, and any further submissions queue
    // indefinitely. Jetty request threads calling
    // `authorizeAsync(...).get()` are then stuck waiting for a slot — that
    // is where thread pool exhaustion begins to cascade into the producer
    // (Jetty) pool.
    private final ExecutorService executor;

    // Stub: in real code, a Dropwizard-managed Apache HttpClient configured
    // against the customer's processor URL.
    // private final HttpClient httpClient;

    public ProcessorCallbackService(int threadPoolSize) {
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
    }

    public Future<String> authorizeAsync(String customerId, long amountCents) {
        return executor.submit(() -> {
            // ANTI-PATTERN: synchronous outbound HTTP call to a customer-
            // supplied processor URL with no per-request socket / read
            // timeout enforced. A misbehaving customer endpoint holds this
            // thread for tens of seconds, multiplied across all 50 threads
            // in the pool.
            //
            //   HttpResponse resp = httpClient.execute(POST customer.processor.url ...);
            //   return parseAuthToken(resp);
            return "auth_" + customerId + "_" + amountCents;
        });
    }
}
