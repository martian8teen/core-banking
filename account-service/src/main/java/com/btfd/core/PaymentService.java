package com.btfd.core;


import com.btfd.common.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class PaymentService {
    private final BankingRepository repo;private final FraudClient fraud;private final PostingService posting;private final BigDecimal threshold;
    public PaymentService(BankingRepository repo,FraudClient fraud,PostingService posting,@Value("${app.approval-threshold}")BigDecimal threshold){this.repo=repo;this.fraud=fraud;this.posting=posting;this.threshold=threshold;}
    @Transactional public BankingRepository.Payment submit(PaymentRequest r,Actor actor){
        validate(r,actor);repo.lock();var account=repo.account(r.accountNumber());actor.requireBranch(account.branch());
        var fingerprint=fingerprint(r,actor);
        var old=repo.find(r.reference());if(old.isPresent()){
            if(!old.get().fingerprint().equals(fingerprint))throw new ResponseStatusException(HttpStatus.CONFLICT,"Reference already used with different request");return old.get();}
        if(r.targetAccount()!=null){var target=repo.account(r.targetAccount());actor.requireBranch(target.branch());}
        if(r.cardId()!=null){var card=repo.card(r.cardId());if(!card.accountId().equals(account.id()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Card does not belong to account");}
        var result=fraud.evaluate(new FraudRequest(r.amount(),r.channel(),r.newBeneficiary(),r.unusualLocation(),r.recognizedDevice(),repo.recent(account.id(),Instant.now().minusSeconds(60))));
        String state=switch(result.decision()){case BLOCK->"BLOCKED";case REVIEW_REQUIRED->"FRAUD_REVIEW";case APPROVE->requiresChecker(r.channel(),r.amount())?"PENDING_APPROVAL":"READY";};
        var payment=new BankingRepository.Payment(r.reference(),account.id(),r.targetAccount(),r.cardId(),r.amount(),r.channel().name(),r.operation().name(),account.branch(),actor.id(),state,result.score(),String.join(",",result.reasons()),fingerprint,null,null);
        repo.insert(payment);repo.audit(r.reference(),actor.id(),state);if("READY".equals(state))posting.post(payment);var persisted=repo.payment(r.reference());repo.enqueue(persisted);return persisted;
    }
    @Transactional public BankingRepository.Payment decide(String reference,Actor actor,boolean approve,boolean fraudReview){
        repo.lock();var p=repo.payment(reference);actor.requireBranch(p.branch());
        if(fraudReview){if(!"FRAUD_ANALYST".equals(actor.role()))throw forbidden();if(!"FRAUD_REVIEW".equals(p.status()))throw conflict();repo.reviewer(reference,actor.id());}
        else{if(!"MANAGER".equals(actor.role())||actor.id().equals(p.maker()))throw forbidden();if(!"PENDING_APPROVAL".equals(p.status()))throw conflict();repo.checker(reference,actor.id());}
        repo.audit(reference,actor.id(),approve?(fraudReview?"FRAUD_CLEARED":"MANAGER_APPROVED"):"REVIEW_REJECTED");
        if(!approve)repo.status(reference,"REJECTED");
        else if(fraudReview&&requiresChecker(PaymentChannel.valueOf(p.channel()),p.amount()))repo.status(reference,"PENDING_APPROVAL");
        else posting.post(p);
        var persisted=repo.payment(reference);repo.enqueue(persisted);return persisted;
    }
    private boolean requiresChecker(PaymentChannel channel,BigDecimal amount){return channel==PaymentChannel.BRANCH&&amount.compareTo(threshold)>=0;}
    private void validate(PaymentRequest r,Actor actor){
        boolean branch=r.channel()==PaymentChannel.BRANCH;
        if(branch && !("TELLER".equals(actor.role())||"MANAGER".equals(actor.role())))throw forbidden();
        if(!branch && !"NETWORK".equals(actor.role()))throw forbidden();
        if(branch && !(r.operation()==Operation.DEPOSIT||r.operation()==Operation.WITHDRAWAL||r.operation()==Operation.TRANSFER))bad("Invalid branch operation");
        if(!branch&&r.operation()!=(r.channel()==PaymentChannel.CREDIT_CARD?Operation.CREDIT_PURCHASE:Operation.EXTERNAL_DEBIT))bad("Invalid channel operation");
        if(r.operation()==Operation.TRANSFER){if(r.targetAccount()==null||r.targetAccount().equals(r.accountNumber()))bad("Different target account required");}else if(r.targetAccount()!=null)bad("Unexpected target account");
        boolean card=r.channel()==PaymentChannel.CREDIT_CARD||r.channel()==PaymentChannel.DEBIT_CARD;
        if(card!=(r.cardId()!=null))bad("Card ID required only for card channels");
    }
    private String fingerprint(PaymentRequest r,Actor a){
        try {String value=String.join("|",r.accountNumber(),Objects.toString(r.targetAccount(),""),Objects.toString(r.cardId(),""),r.amount().stripTrailingZeros().toPlainString(),r.channel().name(),r.operation().name(),String.valueOf(r.newBeneficiary()),String.valueOf(r.unusualLocation()),String.valueOf(r.recognizedDevice()),a.id());return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(java.security.NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}
    }
    private void bad(String message){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
    private ResponseStatusException forbidden(){return new ResponseStatusException(HttpStatus.FORBIDDEN,"Operation not permitted");}
    private ResponseStatusException conflict(){return new ResponseStatusException(HttpStatus.CONFLICT,"Transaction is not awaiting this decision");}
}
