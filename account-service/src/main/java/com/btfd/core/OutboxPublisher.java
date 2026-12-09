package com.btfd.core;
import com.btfd.common.BankingEvent;
import com.btfd.common.JournalLine;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
import org.slf4j.LoggerFactory;
@Component @ConditionalOnProperty(name="app.outbox.enabled",havingValue="true",matchIfMissing=true)
public class OutboxPublisher {
    private final JdbcTemplate db;private final KafkaTemplate<String,String> kafka;private final ObjectMapper json;
    public OutboxPublisher(JdbcTemplate db,KafkaTemplate<String,String> kafka,ObjectMapper json){this.db=db;this.kafka=kafka;this.json=json;}
    @Scheduled(fixedDelay=2000) public void publish(){
        var events=db.query("SELECT o.*,p.branch FROM banking_outbox o JOIN payments p ON p.reference=o.reference WHERE o.published=FALSE ORDER BY o.created_at,o.id LIMIT 50",(r,i)->new BankingEvent(r.getString("id"),r.getString("reference"),r.getString("account_id"),r.getBigDecimal("amount"),r.getString("channel"),r.getString("status"),r.getString("branch"),List.of()));
        for(var pending:events){try {
            var lines="POSTED".equals(pending.status())?db.query("SELECT ledger_account,side,amount FROM journal WHERE reference=? ORDER BY side",(rs,i)->new JournalLine(rs.getString(1),rs.getString(2),rs.getBigDecimal(3)),pending.reference()):List.<JournalLine>of();
            var event=new BankingEvent(pending.eventId(),pending.reference(),pending.accountNumber(),pending.amount(),pending.channel(),pending.status(),pending.branch(),lines);
            kafka.send("btfd.v6.banking-events",event.reference(),json.writeValueAsString(event)).get(5,TimeUnit.SECONDS);db.update("UPDATE banking_outbox SET published=TRUE WHERE id=?",event.eventId());}
            catch(Exception ex){LoggerFactory.getLogger(getClass()).warn("Outbox retry for {}: {}",pending.eventId(),ex.getClass().getSimpleName());break;}}
    }
}
