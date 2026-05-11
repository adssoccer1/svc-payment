package com.example.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;

public class PaymentConfiguration extends Configuration {

    // ANTI-PATTERN: "big pipe" — Jetty request thread pool, sized for traffic.
    // Backed by `server.maxThreads: 1024` in config.yml. This is the producer
    // pool that will pile up in WAITING state once the callback executor
    // below saturates.
    @JsonProperty
    private int jettyThreadPoolSize = 1024;

    // ANTI-PATTERN: "small pipe" — outbound processor callback executor.
    // 20:1 mismatch with the Jetty pool above. Combined with synchronous
    // future.get() in PaymentResource.charge(), slow callbacks can still
    // exhaust the callback pool even when Jetty uses a bounded wait
    // (processorCallback.timeoutMs).
    @JsonProperty("processorCallback")
    private ProcessorCallbackConfig processorCallback = new ProcessorCallbackConfig();

    public int getJettyThreadPoolSize() {
        return jettyThreadPoolSize;
    }

    public ProcessorCallbackConfig getProcessorCallback() {
        return processorCallback;
    }

    public static class ProcessorCallbackConfig {
        @JsonProperty
        public int threadPoolSize = 50;
        /** Connect/read timeout for outbound processor HTTP and Jetty wait on {@code future.get()}. */
        @JsonProperty
        public long timeoutMs = 15000;
    }
}
