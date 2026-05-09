package com.example.payment;

class ProcessorClient {
    static String authorizeBlocking(String customerId, long amountCents) {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "auth_" + customerId + "_" + amountCents;
    }
}
