package com.btfd.payment;
import com.btfd.common.PaymentRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="transaction-service")
public interface CorePaymentClient {
    @PostMapping("/internal/payments") JsonNode submit(@RequestHeader("X-Internal-Secret") String secret,@RequestBody PaymentRequest request);
    @GetMapping("/internal/payments/{ref}") JsonNode status(@RequestHeader("X-Internal-Secret") String secret,@PathVariable("ref") String reference);
}
