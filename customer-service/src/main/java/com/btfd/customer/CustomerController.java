package com.btfd.customer;
import com.btfd.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;
@RestController
public class CustomerController {
    private final CustomerService service;private final String secret;
    public CustomerController(CustomerService service,@Value("${app.internal-secret}") String secret){this.service=service;this.secret=secret;}
    public record NewCustomer(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,40}") String id,@NotBlank @Size(max=120) String fullName){}
    @GetMapping("/api/customers") @PreAuthorize("hasAnyRole('TELLER','MANAGER','AUDITOR')") public List<Map<String,Object>> list(@AuthenticationPrincipal Jwt jwt){return service.list(jwt);}
    @PostMapping("/api/customers") @PreAuthorize("hasAnyRole('TELLER','MANAGER')") public Map<String,String> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody NewCustomer request){return service.create(request.id(),request.fullName(),jwt);}
    @PostMapping("/api/customers/{id}/verify") @PreAuthorize("hasRole('MANAGER')") public Map<String,String> verify(@AuthenticationPrincipal Jwt jwt,@PathVariable String id){return service.verify(id,jwt);}
    @GetMapping("/internal/customers/{id}") public CustomerProfile get(@RequestHeader("X-Internal-Secret") String key,@PathVariable String id){Secrets.require(key,secret);return service.get(id);}
    @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class) public ResponseEntity<Map<String,String>> duplicate(){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","Customer already exists"));}
}
