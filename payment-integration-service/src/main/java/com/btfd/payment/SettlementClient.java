package com.btfd.payment;
import com.btfd.common.SettlementReservation;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="settlement-service")
public interface SettlementClient {
    @PostMapping("/internal/settlement/reserve") JsonNode reserve(@RequestHeader("X-Internal-Secret") String secret,@RequestBody SettlementReservation request);
    @PostMapping("/internal/settlement/{ref}/confirm") JsonNode confirm(@RequestHeader("X-Internal-Secret") String secret,@PathVariable("ref") String reference);
    @PostMapping("/internal/settlement/{ref}/cancel") JsonNode cancel(@RequestHeader("X-Internal-Secret") String secret,@PathVariable("ref") String reference);
}
