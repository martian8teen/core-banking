package com.btfd.core;
import com.btfd.common.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class FraudClient {
    private final FraudFeignClient client;private final String secret;
    public FraudClient(FraudFeignClient client,@Value("${app.internal-secret}")String secret){this.client=client;this.secret=secret;}
    public FraudResult evaluate(FraudRequest request){
        try {var result=client.evaluate(secret,request);if(result==null||result.decision()==null||result.reasons()==null)throw new IllegalStateException("Incomplete fraud result");return result;}
        catch(RuntimeException ex){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Fraud service unavailable; no posting performed",ex);}
    }
}
