package com.btfd.kyc;
import com.btfd.common.CustomerProfile;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class KycService {
    private final CustomerClient customers;private final String secret;
    public KycService(CustomerClient customers,@Value("${app.internal-secret}") String secret){this.customers=customers;this.secret=secret;}
    public CustomerProfile status(String id,Jwt jwt){
        var customer=customers.get(secret,id);
        if(!"AUDITOR".equals(jwt.getClaimAsString("role"))&&!customer.branch().equals(jwt.getClaimAsString("branch")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Outside assigned branch");
        return customer;
    }
    public JsonNode verify(String id,String token,Jwt jwt){status(id,jwt);return customers.verify(token,id);}
}
