package com.btfd.card;
import com.btfd.common.CardRequest;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/cards")
public class CardController {
    private final CardService service;
    public CardController(CardService service){this.service=service;}
    @GetMapping @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')") public JsonNode list(@RequestHeader("Authorization") String token){return service.list(token);}
    @PostMapping @PreAuthorize("hasRole('MANAGER')") public JsonNode issue(@RequestHeader("Authorization") String token,@Valid @RequestBody CardRequest r){return service.issue(token,r);}
}
