package com.btfd.card;
import com.btfd.common.CardRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="account-service")
public interface AccountClient {
    @GetMapping("/api/cards") JsonNode list(@RequestHeader("Authorization") String token);
    @PostMapping("/api/cards") JsonNode issue(@RequestHeader("Authorization") String token,@RequestBody CardRequest request);
}
