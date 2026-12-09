package com.btfd.core;


import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.transaction.support.TransactionTemplate;
@Component
public class DemoSeed implements CommandLineRunner {
    private final JdbcTemplate db; private final TransactionTemplate tx;
    public DemoSeed(JdbcTemplate db,TransactionTemplate tx){this.db=db;this.tx=tx;}
    @Override public void run(String...args){tx.executeWithoutResult(s->{
        if(db.queryForObject("SELECT COUNT(*) FROM operation_lock WHERE id=1",Integer.class)>0)return;
        db.update("INSERT INTO operation_lock VALUES(1)");
        seed("CUST001","Ravi Kumar","BR001","ACC1001","100000.00");
        seed("CUST002","Priya Raman","BR001","ACC1002","20000.00");
        seed("CUST003","Arun Raj","BR002","ACC2001","15000.00");
        db.update("INSERT INTO cards VALUES(?,?,?,?,?,?)","DEBIT1001","ACC1001","DEBIT",BigDecimal.ZERO,BigDecimal.ZERO,"ACTIVE");
        db.update("INSERT INTO cards VALUES(?,?,?,?,?,?)","CREDIT1001","ACC1001","CREDIT",new BigDecimal("100000.00"),BigDecimal.ZERO,"ACTIVE");
    });}
    private void seed(String customer,String name,String branch,String account,String amount){
        db.update("INSERT INTO accounts VALUES(?,?,?,?,?,?)",account,customer,branch,"SAVINGS",new BigDecimal(amount),"ACTIVE");
        String ref="OPEN-"+account;
        db.update("INSERT INTO payments(reference,account_id,amount,channel,operation,branch,maker,status,fraud_score,fraud_reasons,fingerprint) VALUES(?,?,?,?,?,?,?,?,?,?,?)",ref,account,new BigDecimal(amount),"BRANCH","DEPOSIT",branch,"SYSTEM","POSTED",0,"OPENING_BALANCE","seed");
        db.update("INSERT INTO journal VALUES(?,?,?,?,?)",UUID.randomUUID().toString(),ref,"CASH", "DEBIT",new BigDecimal(amount));
        db.update("INSERT INTO journal VALUES(?,?,?,?,?)",UUID.randomUUID().toString(),ref,"DEPOSIT:"+account,"CREDIT",new BigDecimal(amount));
        db.update("INSERT INTO banking_outbox(id,reference,account_id,amount,channel,status) VALUES(?,?,?,?,?,?)",UUID.randomUUID().toString(),ref,account,new BigDecimal(amount),"BRANCH","POSTED");
    }
}
