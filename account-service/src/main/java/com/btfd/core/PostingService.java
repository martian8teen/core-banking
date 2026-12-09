package com.btfd.core;


import java.math.BigDecimal;
import com.btfd.common.Operation;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class PostingService {
    private final BankingRepository repository;
    public PostingService(BankingRepository repository){this.repository=repository;}
    // Caller owns the database transaction and operation lock.
    public boolean post(BankingRepository.Payment p){
        var source=repository.account(p.accountNumber());
        if(!"ACTIVE".equals(source.status()))return reject(p,"ACCOUNT_INACTIVE");
        var amount=p.amount();var operation=Operation.valueOf(p.operation());
        if(operation==Operation.CREDIT_PURCHASE||"DEBIT_CARD".equals(p.channel())){
            var card=repository.card(p.cardId());
            if(!"ACTIVE".equals(card.status())||!card.accountId().equals(source.id())||!card.type().equals(operation==Operation.CREDIT_PURCHASE?"CREDIT":"DEBIT"))return reject(p,"CARD_INVALID");
            if(operation==Operation.CREDIT_PURCHASE){
                if(card.limit().subtract(card.used()).compareTo(amount)<0)return reject(p,"CREDIT_LIMIT_EXCEEDED");
                repository.creditUsed(card.id(),amount);journal(p,"CARD_RECEIVABLE:"+card.id(),"CLEARING:"+p.channel());return complete(p);
            }
        }
        if(operation==Operation.DEPOSIT){repository.balance(source.id(),amount);journal(p,"CASH","DEPOSIT:"+source.id());return complete(p);}
        if(source.balance().compareTo(amount)<0)return reject(p,"INSUFFICIENT_FUNDS");
        if(operation==Operation.TRANSFER){
            var target=repository.account(p.targetAccount());if(!"ACTIVE".equals(target.status()))return reject(p,"TARGET_INACTIVE");
            repository.balance(source.id(),amount.negate());repository.balance(target.id(),amount);journal(p,"DEPOSIT:"+source.id(),"DEPOSIT:"+target.id());
        }else{
            repository.balance(source.id(),amount.negate());journal(p,"DEPOSIT:"+source.id(),operation==Operation.WITHDRAWAL?"CASH":"CLEARING:"+p.channel());
        }
        return complete(p);
    }
    private void journal(BankingRepository.Payment p,String debit,String credit){repository.journal(p.reference(),debit,"DEBIT",p.amount());repository.journal(p.reference(),credit,"CREDIT",p.amount());}
    private boolean complete(BankingRepository.Payment p){repository.status(p.reference(),"POSTED");repository.audit(p.reference(),"SYSTEM","POSTED");return true;}
    private boolean reject(BankingRepository.Payment p,String reason){repository.status(p.reference(),"REJECTED");repository.audit(p.reference(),"SYSTEM",reason);return false;}
}
