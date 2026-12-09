package com.btfd.transaction;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="account-service")
public interface AccountClient {
    @PostMapping("/api/transactions") JsonNode submit(@RequestHeader("Authorization") String token,@RequestBody PaymentRequest request);
    @GetMapping("/api/transactions") JsonNode list(@RequestHeader("Authorization") String token);
    @GetMapping("/api/transactions/{ref}") JsonNode get(@RequestHeader("Authorization") String token,@PathVariable("ref") String ref);
    @PostMapping("/api/transactions/{ref}/approval") JsonNode approve(@RequestHeader("Authorization") String token,@PathVariable("ref") String ref,@RequestBody DecisionRequest request);
    @PostMapping("/api/transactions/{ref}/fraud-review") JsonNode review(@RequestHeader("Authorization") String token,@PathVariable("ref") String ref,@RequestBody DecisionRequest request);
    @PostMapping("/internal/payments") JsonNode external(@RequestHeader("X-Internal-Secret") String secret,@RequestBody PaymentRequest request);
    @GetMapping("/internal/payments/{ref}") JsonNode externalStatus(@RequestHeader("X-Internal-Secret") String secret,@PathVariable("ref") String ref);
}
