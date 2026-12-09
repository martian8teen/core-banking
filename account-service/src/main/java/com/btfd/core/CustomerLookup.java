package com.btfd.core;
import com.btfd.common.CustomerProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class CustomerLookup {
    private final CustomerClient client; private final String secret;
    public CustomerLookup(CustomerClient client,@Value("${app.internal-secret}") String secret){this.client=client;this.secret=secret;}
    public CustomerProfile get(String id){
        try {return client.get(secret,id);} catch(RuntimeException ex){
            for(Throwable cause=ex;cause!=null;cause=cause.getCause())if(cause instanceof feign.FeignException.NotFound)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Customer service unavailable",ex);
        }
    }
}
