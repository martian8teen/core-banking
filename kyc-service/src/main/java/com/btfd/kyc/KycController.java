package com.btfd.kyc;
import com.btfd.common.CustomerProfile;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
public class KycController {
    private final KycService service;
    public KycController(KycService service){this.service=service;}
    @GetMapping("/api/kyc/{id}") @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')")
    public CustomerProfile status(@PathVariable String id,@AuthenticationPrincipal Jwt jwt){return service.status(id,jwt);}
    @PostMapping({"/api/kyc/{id}/verify","/api/customers/{id}/verify"}) @PreAuthorize("hasRole('MANAGER')")
    public JsonNode verify(@PathVariable String id,@RequestHeader("Authorization") String token,@AuthenticationPrincipal Jwt jwt){return service.verify(id,token,jwt);}
}
