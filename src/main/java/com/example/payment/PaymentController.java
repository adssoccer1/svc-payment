package com.example.payment;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/charge")
    public PaymentService.PaymentResult charge(@RequestBody ChargeRequest req) {
        return paymentService.charge(req.customerId(), req.amountCents());
    }

    public record ChargeRequest(String customerId, long amountCents) {}
}
