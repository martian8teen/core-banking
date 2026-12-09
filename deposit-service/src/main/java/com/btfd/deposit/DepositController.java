package com.btfd.deposit;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @PreAuthorize("hasAnyRole('TELLER','MANAGER')")
public class DepositController {
    private final DepositService service;
    public DepositController(DepositService service){this.service=service;}
    @PostMapping("/api/deposits") public JsonNode deposit(@RequestHeader("Authorization") String token,@Valid @RequestBody CashRequest r){return service.deposit(token,r);}
    @PostMapping("/api/withdrawals") public JsonNode withdraw(@RequestHeader("Authorization") String token,@Valid @RequestBody CashRequest r){return service.withdraw(token,r);}
}
