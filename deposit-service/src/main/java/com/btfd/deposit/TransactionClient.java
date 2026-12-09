package com.btfd.deposit;
import com.btfd.common.PaymentRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="transaction-service")
public interface TransactionClient {
    @PostMapping("/api/transactions") JsonNode submit(@RequestHeader("Authorization") String token,@RequestBody PaymentRequest request);
}
