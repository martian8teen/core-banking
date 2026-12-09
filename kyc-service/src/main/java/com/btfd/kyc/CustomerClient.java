package com.btfd.kyc;
import com.btfd.common.CustomerProfile;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="customer-service")
public interface CustomerClient {
    @GetMapping("/internal/customers/{id}") CustomerProfile get(@RequestHeader("X-Internal-Secret") String key,@PathVariable("id") String id);
    @PostMapping("/api/customers/{id}/verify") JsonNode verify(@RequestHeader("Authorization") String token,@PathVariable("id") String id);
}
