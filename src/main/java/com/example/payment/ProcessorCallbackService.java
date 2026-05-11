package com.example.payment;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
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
    private final HttpClient httpClient;
    private final long timeoutMs;

    public ProcessorCallbackService(int threadPoolSize, long timeoutMs) {
        this.timeoutMs = timeoutMs;
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    public long getCallbackTimeoutMs() {
        return timeoutMs;
    }

    public Future<String> authorizeAsync(String customerId, long amountCents) {
        return executor.submit(() -> {
            // Outbound GET uses connect + request timeouts derived from configured timeoutMs.
            String q = URLEncoder.encode(customerId, StandardCharsets.UTF_8);
            URI uri = URI.create("https://example.com/processor?customerId=" + q);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofMillis(timeoutMs))
                    .GET()
                    .build();
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return "auth_" + customerId + "_" + amountCents;
            }
            throw new IllegalStateException(
                    "processor returned HTTP " + response.statusCode());
        });
    }
}
