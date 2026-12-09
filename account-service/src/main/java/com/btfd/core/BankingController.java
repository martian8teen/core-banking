package com.btfd.core;


import com.btfd.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Map;
import java.util.List;
@RestController @RequestMapping("/api")
public class BankingController {
    private final BankingRepository repo;private final PaymentService payments;private final CustomerLookup customers;
    public BankingController(BankingRepository repo,PaymentService payments,CustomerLookup customers){this.repo=repo;this.payments=payments;this.customers=customers;}
    public record NewAccount(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String id,@NotBlank String customerId,@NotBlank @Pattern(regexp="SAVINGS|CURRENT") String type){}
    public record NewCard(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String id,@NotBlank String accountNumber,@NotBlank @Pattern(regexp="DEBIT|CREDIT") String type,@NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal creditLimit){}
    public record Decision(@NotNull Boolean approve){}
    @GetMapping("/accounts") @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')") public List<Map<String,Object>> accounts(@AuthenticationPrincipal Jwt jwt){return repo.accounts(Actor.from(jwt));}
    @PostMapping("/accounts") @PreAuthorize("hasAnyRole('TELLER','MANAGER')") @Transactional public Map<String,String> account(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody NewAccount r){var a=Actor.from(jwt);var customer=customers.get(r.customerId());a.requireBranch(customer.branch());if(!"VERIFIED".equals(customer.kycStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"KYC approval required");repo.createAccount(r.id(),r.customerId(),r.type(),a);repo.audit(r.id(),a.id(),"ACCOUNT_CREATED");return Map.of("id",r.id(),"status","ACTIVE");}
    @GetMapping("/cards") @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')") public List<Map<String,Object>> cards(@AuthenticationPrincipal Jwt jwt){return repo.cards(Actor.from(jwt));}
    @PostMapping("/cards") @PreAuthorize("hasRole('MANAGER')") @Transactional public Map<String,String> card(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody NewCard r){var a=Actor.from(jwt);var account=repo.account(r.accountNumber());a.requireBranch(account.branch());if(!"ACTIVE".equals(account.status())||("CREDIT".equals(r.type())&&r.creditLimit().signum()<=0)||("DEBIT".equals(r.type())&&r.creditLimit().signum()!=0))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid account or credit limit");repo.createCard(r.id(),r.accountNumber(),r.type(),r.creditLimit());repo.audit(r.id(),a.id(),"DEMO_CARD_CREATED");return Map.of("id",r.id(),"status","ACTIVE");}
    @PostMapping("/transactions") @PreAuthorize("hasAnyRole('TELLER','MANAGER')") public BankingRepository.Payment submit(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody PaymentRequest request){return payments.submit(request,Actor.from(jwt));}
    @GetMapping("/transactions") @PreAuthorize("hasAnyRole('TELLER','MANAGER','FRAUD_ANALYST','AUDITOR')") public List<BankingRepository.Payment> list(@AuthenticationPrincipal Jwt jwt){return repo.payments(Actor.from(jwt));}
    @GetMapping("/transactions/{ref}") @PreAuthorize("hasAnyRole('TELLER','MANAGER','FRAUD_ANALYST','AUDITOR')") public BankingRepository.Payment get(@AuthenticationPrincipal Jwt jwt,@PathVariable String ref){var p=repo.payment(ref);Actor.from(jwt).requireBranch(p.branch());return p;}
    @PostMapping("/transactions/{ref}/approval") @PreAuthorize("hasRole('MANAGER')") public BankingRepository.Payment approve(@AuthenticationPrincipal Jwt jwt,@PathVariable String ref,@Valid @RequestBody Decision d){return payments.decide(ref,Actor.from(jwt),d.approve(),false);}
    @PostMapping("/transactions/{ref}/fraud-review") @PreAuthorize("hasRole('FRAUD_ANALYST')") public BankingRepository.Payment review(@AuthenticationPrincipal Jwt jwt,@PathVariable String ref,@Valid @RequestBody Decision d){return payments.decide(ref,Actor.from(jwt),d.approve(),true);}
    @GetMapping("/transactions/{ref}/ledger") @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')") public List<Map<String,Object>> ledger(@AuthenticationPrincipal Jwt jwt,@PathVariable String ref){Actor.from(jwt).requireBranch(repo.payment(ref).branch());return repo.ledger(ref);}
    @GetMapping("/audit") @PreAuthorize("hasRole('AUDITOR')") public List<Map<String,Object>> audit(){return repo.auditEvents();}
    @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class) public org.springframework.http.ResponseEntity<Map<String,String>> duplicate(){return org.springframework.http.ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Identifier already exists"));}
}
