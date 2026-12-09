package com.btfd.transaction;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
public class TransactionController {
    private final TransactionService service; private final String secret;
    public TransactionController(TransactionService service,@Value("${app.internal-secret}") String secret){this.service=service;this.secret=secret;}
    @PostMapping("/api/transactions") @PreAuthorize("hasAnyRole('TELLER','MANAGER')")
    public JsonNode submit(@RequestHeader("Authorization") String token,@Valid @RequestBody PaymentRequest request){return service.branch(token,request);}
    @GetMapping("/api/transactions") @PreAuthorize("hasAnyRole('TELLER','MANAGER','FRAUD_ANALYST','AUDITOR')")
    public JsonNode list(@RequestHeader("Authorization") String token){return service.list(token);}
    @GetMapping("/api/transactions/{ref}") @PreAuthorize("hasAnyRole('TELLER','MANAGER','FRAUD_ANALYST','AUDITOR')")
    public JsonNode get(@RequestHeader("Authorization") String token,@PathVariable String ref){return service.get(token,ref);}
    @PostMapping("/api/transactions/{ref}/approval") @PreAuthorize("hasRole('MANAGER')")
    public JsonNode approve(@RequestHeader("Authorization") String token,@PathVariable String ref,@Valid @RequestBody DecisionRequest request){return service.decide(token,ref,request,false);}
    @PostMapping("/api/transactions/{ref}/fraud-review") @PreAuthorize("hasRole('FRAUD_ANALYST')")
    public JsonNode review(@RequestHeader("Authorization") String token,@PathVariable String ref,@Valid @RequestBody DecisionRequest request){return service.decide(token,ref,request,true);}
    @PostMapping("/internal/payments")
    public JsonNode external(@RequestHeader("X-Internal-Secret") String key,@Valid @RequestBody PaymentRequest request){Secrets.require(key,secret);return service.external(key,request);}
    @GetMapping("/internal/payments/{ref}")
    public JsonNode status(@RequestHeader("X-Internal-Secret") String key,@PathVariable String ref){Secrets.require(key,secret);return service.externalStatus(key,ref);}
}
