package com.btfd.card;
import com.btfd.common.CardRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class CardService {
    private final AccountClient accounts;
    public CardService(AccountClient accounts){this.accounts=accounts;}
    public JsonNode list(String token){return accounts.list(token);}
    public JsonNode issue(String token,CardRequest r){
        if(("DEBIT".equals(r.type())&&r.creditLimit().signum()!=0)||("CREDIT".equals(r.type())&&r.creditLimit().signum()<=0))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid card credit limit");
        return accounts.issue(token,r);
    }
}
