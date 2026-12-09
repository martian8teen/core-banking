package com.btfd.core;


import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Repository
public class BankingRepository {
    private final JdbcTemplate db;
    public BankingRepository(JdbcTemplate db){this.db=db;}
    public record Account(String id,String customerId,String branch,String type,BigDecimal balance,String status){}
    public record Card(String id,String accountId,String type,BigDecimal limit,BigDecimal used,String status){}
    public record Payment(String reference,String accountNumber,String targetAccount,String cardId,BigDecimal amount,String channel,String operation,String branch,String maker,String status,int fraudScore,String fraudReasons,String fingerprint,String checker,String fraudReviewer){}
    public void lock(){db.queryForObject("SELECT id FROM operation_lock WHERE id=1 FOR UPDATE",Integer.class);}
    public Account account(String id){return db.query("SELECT * FROM accounts WHERE id=?",(r,i)->new Account(r.getString("id"),r.getString("customer_id"),r.getString("branch"),r.getString("account_type"),r.getBigDecimal("balance"),r.getString("status")),id).stream().findFirst().orElseThrow(()->missing("Account"));}
    public Card card(String id){return db.query("SELECT * FROM cards WHERE id=?",(r,i)->new Card(r.getString("id"),r.getString("account_id"),r.getString("card_type"),r.getBigDecimal("credit_limit"),r.getBigDecimal("used_credit"),r.getString("status")),id).stream().findFirst().orElseThrow(()->missing("Card"));}
    private Payment map(java.sql.ResultSet r,int i)throws java.sql.SQLException{return new Payment(r.getString("reference"),r.getString("account_id"),r.getString("target_account"),r.getString("card_id"),r.getBigDecimal("amount"),r.getString("channel"),r.getString("operation"),r.getString("branch"),r.getString("maker"),r.getString("status"),r.getInt("fraud_score"),r.getString("fraud_reasons"),r.getString("fingerprint"),r.getString("checker"),r.getString("fraud_reviewer"));}
    public Optional<Payment> find(String reference){return db.query("SELECT * FROM payments WHERE reference=?",this::map,reference).stream().findFirst();}
    public Payment payment(String reference){return find(reference).orElseThrow(()->missing("Transaction"));}
    public int recent(String account,java.time.Instant since){return db.queryForObject("SELECT COUNT(*) FROM payments WHERE account_id=? AND created_at>=? AND maker<>'SYSTEM'",Integer.class,account,java.sql.Timestamp.from(since));}
    public void insert(Payment p){db.update("INSERT INTO payments(reference,account_id,target_account,card_id,amount,channel,operation,branch,maker,status,fraud_score,fraud_reasons,fingerprint) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",p.reference(),p.accountNumber(),p.targetAccount(),p.cardId(),p.amount(),p.channel(),p.operation(),p.branch(),p.maker(),p.status(),p.fraudScore(),p.fraudReasons(),p.fingerprint());}
    public void status(String reference,String status){db.update("UPDATE payments SET status=? WHERE reference=?",status,reference);}
    public void enqueue(Payment p){db.update("INSERT INTO banking_outbox(id,reference,account_id,amount,channel,status) VALUES(?,?,?,?,?,?)",UUID.randomUUID().toString(),p.reference(),p.accountNumber(),p.amount(),p.channel(),p.status());}
    public void checker(String reference,String id){db.update("UPDATE payments SET checker=? WHERE reference=?",id,reference);}
    public void reviewer(String reference,String id){db.update("UPDATE payments SET fraud_reviewer=? WHERE reference=?",id,reference);}
    public void balance(String id,BigDecimal delta){db.update("UPDATE accounts SET balance=balance+? WHERE id=?",delta,id);}
    public void creditUsed(String id,BigDecimal amount){db.update("UPDATE cards SET used_credit=used_credit+? WHERE id=?",amount,id);}
    public void journal(String ref,String ledger,String side,BigDecimal amount){db.update("INSERT INTO journal(id,reference,ledger_account,side,amount) VALUES(?,?,?,?,?)",UUID.randomUUID().toString(),ref,ledger,side,amount);}
    public void audit(String ref,String actor,String action){db.update("INSERT INTO audit_events(id,reference,actor,action) VALUES(?,?,?,?)",UUID.randomUUID().toString(),ref,actor,action);}
    public List<Map<String,Object>> accounts(Actor a){return a.global()?db.queryForList("SELECT * FROM accounts ORDER BY id"):db.queryForList("SELECT * FROM accounts WHERE branch=? ORDER BY id",a.branch());}
    public List<Payment> payments(Actor a){return a.global()?db.query("SELECT * FROM payments ORDER BY created_at DESC,reference",this::map):db.query("SELECT * FROM payments WHERE branch=? ORDER BY created_at DESC,reference",this::map,a.branch());}
    public List<Map<String,Object>> ledger(String ref){return db.queryForList("SELECT ledger_account,side,amount FROM journal WHERE reference=? ORDER BY side",ref);}
    public List<Map<String,Object>> auditEvents(){return db.queryForList("SELECT * FROM audit_events ORDER BY created_at DESC");}
    public List<Map<String,Object>> cards(Actor a){return a.global()?db.queryForList("SELECT c.* FROM cards c JOIN accounts a ON a.id=c.account_id ORDER BY c.id"):db.queryForList("SELECT c.* FROM cards c JOIN accounts a ON a.id=c.account_id WHERE a.branch=? ORDER BY c.id",a.branch());}
    public void createAccount(String id,String customer,String type,Actor a){db.update("INSERT INTO accounts VALUES(?,?,?,?,?,?)",id,customer,a.branch(),type,BigDecimal.ZERO,"ACTIVE");}
    public void createCard(String id,String account,String type,BigDecimal limit){db.update("INSERT INTO cards VALUES(?,?,?,?,?,?)",id,account,type,limit,BigDecimal.ZERO,"ACTIVE");}
    private ResponseStatusException missing(String entity){return new ResponseStatusException(HttpStatus.NOT_FOUND,entity+" not found");}
}
