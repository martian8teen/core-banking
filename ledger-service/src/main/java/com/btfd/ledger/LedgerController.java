package com.btfd.ledger;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')")
public class LedgerController {
    private final LedgerService service;
    public LedgerController(LedgerService service){this.service=service;}
    @GetMapping("/api/ledger/{ref}") public List<Map<String,Object>> journal(@PathVariable String ref,@AuthenticationPrincipal Jwt jwt){return service.journal(ref,jwt);}
    @GetMapping("/api/ledger") public List<Map<String,Object>> report(@AuthenticationPrincipal Jwt jwt){return service.report(jwt);}
}
