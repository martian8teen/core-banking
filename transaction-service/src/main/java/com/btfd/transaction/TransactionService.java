package com.btfd.transaction;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class TransactionService {
    private final AccountClient accounts;
    public TransactionService(AccountClient accounts){this.accounts=accounts;}
    public JsonNode branch(String token,PaymentRequest request){
        if(request.channel()!=PaymentChannel.BRANCH || request.operation()!=Operation.TRANSFER && request.operation()!=Operation.DEPOSIT && request.operation()!=Operation.WITHDRAWAL)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid branch operation");
        return accounts.submit(token,request);
    }
    public JsonNode external(String secret,PaymentRequest request){
        if(request.channel()==PaymentChannel.BRANCH)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"External channel required");
        return accounts.external(secret,request);
    }
    public JsonNode list(String token){return accounts.list(token);}
    public JsonNode get(String token,String ref){return accounts.get(token,ref);}
    public JsonNode decide(String token,String ref,DecisionRequest request,boolean fraud){return fraud?accounts.review(token,ref,request):accounts.approve(token,ref,request);}
    public JsonNode externalStatus(String secret,String ref){return accounts.externalStatus(secret,ref);}
}
