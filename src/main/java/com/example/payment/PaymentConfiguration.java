package com.example.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;

public class PaymentConfiguration extends Configuration {

    // Jetty request thread pool, backed by `server.maxThreads` in config.yml.
    @JsonProperty
    private int jettyThreadPoolSize = 1024;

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
        public int threadPoolSize = 1024;
        // Bounded authorize latency — enforced via CompletableFuture.orTimeout in PaymentResource.
        @JsonProperty
        public long timeoutMs = 15000;
    }
}
