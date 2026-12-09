package com.btfd.deposit;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
@Service
public class DepositService {
    private final TransactionClient transactions;
    public DepositService(TransactionClient transactions){this.transactions=transactions;}
    public JsonNode deposit(String token,CashRequest request){return submit(token,request,Operation.DEPOSIT);}
    public JsonNode withdraw(String token,CashRequest request){return submit(token,request,Operation.WITHDRAWAL);}
    private JsonNode submit(String token,CashRequest r,Operation operation){
        return transactions.submit(token,new PaymentRequest(r.reference(),r.accountNumber(),null,null,r.amount(),PaymentChannel.BRANCH,operation,false,false,true));
    }
}
