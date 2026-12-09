package com.btfd.ledger;
import com.btfd.common.BankingEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.oauth2.jwt.Jwt;
import java.math.BigDecimal;
import java.util.*;
@Service
public class LedgerService {
    private final JdbcTemplate db;
    public LedgerService(JdbcTemplate db){this.db=db;}
    @Transactional public void project(BankingEvent event){
        if(!"POSTED".equals(event.status()))return;
        if(db.queryForObject("SELECT COUNT(*) FROM ledger_projection WHERE reference=?",Integer.class,event.reference())>0)return;
        if(event.journal()==null||event.journal().isEmpty())throw new IllegalArgumentException("Missing journal");
        BigDecimal debits=BigDecimal.ZERO,credits=BigDecimal.ZERO;
        for(var line:event.journal()){
            if(line.amount().signum()<=0)throw new IllegalArgumentException("Non-positive journal amount");
            if("DEBIT".equals(line.side()))debits=debits.add(line.amount());else if("CREDIT".equals(line.side()))credits=credits.add(line.amount());else throw new IllegalArgumentException("Invalid side");
        }
        if(debits.compareTo(credits)!=0||debits.compareTo(event.amount())!=0)throw new IllegalArgumentException("Unbalanced journal");
        db.update("INSERT INTO ledger_projection VALUES(?,?,?,?,?,?)",event.reference(),event.eventId(),event.branch(),event.accountNumber(),event.channel(),event.amount());
        int i=0;for(var line:event.journal())db.update("INSERT INTO ledger_lines VALUES(?,?,?,?,?)",event.reference(),++i,line.ledgerAccount(),line.side(),line.amount());
    }
    public List<Map<String,Object>> journal(String ref,Jwt jwt){
        var branches=db.queryForList("SELECT branch FROM ledger_projection WHERE reference=?",String.class,ref);
        if(branches.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Ledger projection not available yet; retry after Kafka delivery");
        if(!"AUDITOR".equals(jwt.getClaimAsString("role"))&&!branches.get(0).equals(jwt.getClaimAsString("branch")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Outside assigned branch");
        return db.query("SELECT ledger_account,side,amount FROM ledger_lines WHERE reference=? ORDER BY line_no",(rs,i)->Map.<String,Object>of("ledger_account",rs.getString(1),"side",rs.getString(2),"amount",rs.getBigDecimal(3)),ref);
    }
    public List<Map<String,Object>> report(Jwt jwt){
        return "AUDITOR".equals(jwt.getClaimAsString("role"))?db.queryForList("SELECT * FROM ledger_projection ORDER BY reference"):db.queryForList("SELECT * FROM ledger_projection WHERE branch=? ORDER BY reference",jwt.getClaimAsString("branch"));
    }
}
