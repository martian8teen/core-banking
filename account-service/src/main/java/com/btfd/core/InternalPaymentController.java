package com.btfd.core;


import com.btfd.common.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/internal/payments")
public class InternalPaymentController {
    private final PaymentService payments;private final BankingRepository repo;private final String secret;
    public InternalPaymentController(PaymentService payments,BankingRepository repo,@Value("${app.internal-secret}") String secret){this.payments=payments;this.repo=repo;this.secret=secret;}
    @PostMapping public BankingRepository.Payment submit(@RequestHeader("X-Internal-Secret") String credential,@Valid @RequestBody PaymentRequest r){Secrets.require(credential,secret);return payments.submit(r,Actor.network());}
    @GetMapping("/{ref}") public BankingRepository.Payment status(@RequestHeader("X-Internal-Secret") String credential,@PathVariable String ref){Secrets.require(credential,secret);var p=repo.payment(ref);if(!"PAYMENT_SWITCH".equals(p.maker()))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"External payment not found");return p;}
}
