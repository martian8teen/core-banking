package com.btfd.customer;
import com.btfd.common.CustomerProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.boot.CommandLineRunner;
import java.util.*;
@Service
public class CustomerService implements CommandLineRunner {
    private final CustomerRepository repo;
    public CustomerService(CustomerRepository repo){this.repo=repo;}
    public List<Map<String,Object>> list(Jwt jwt){return repo.list(jwt.getClaimAsString("branch"),"AUDITOR".equals(jwt.getClaimAsString("role")));}
    @Transactional public Map<String,String> create(String id,String name,Jwt jwt){repo.create(id,name,jwt.getClaimAsString("branch"),"PENDING");repo.audit(id,jwt.getSubject(),"CUSTOMER_CREATED");return Map.of("id",id,"kycStatus","PENDING");}
    @Transactional public Map<String,String> verify(String id,Jwt jwt){var customer=repo.get(id);if(!customer.branch().equals(jwt.getClaimAsString("branch")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Outside assigned branch");if(!"VERIFIED".equals(customer.kycStatus())){repo.verify(id);repo.audit(id,jwt.getSubject(),"KYC_VERIFIED_DEMO");}return Map.of("id",id,"kycStatus","VERIFIED");}
    public CustomerProfile get(String id){return repo.get(id);}
    public void run(String... args){repo.seed("CUST001","Ravi Kumar","BR001");repo.seed("CUST002","Priya Raman","BR001");repo.seed("CUST003","Arun Raj","BR002");}
}
