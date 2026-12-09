package com.btfd.notification;
import com.btfd.common.BankingEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
@Component
public class NotificationConsumer {
    private final JdbcTemplate db;private final ObjectMapper mapper;
    public NotificationConsumer(JdbcTemplate db,ObjectMapper mapper){this.db=db;this.mapper=mapper;}
    @KafkaListener(topics="btfd.v6.banking-events") public void consume(String payload) throws Exception {
        var event=mapper.readValue(payload,BankingEvent.class);
        try {db.update("INSERT INTO notifications(event_id,reference,account_id,amount,channel,status) VALUES(?,?,?,?,?,?)",event.eventId(),event.reference(),event.accountNumber(),event.amount(),event.channel(),event.status());}
        catch(DuplicateKeyException ex){/* Existing event ID: Kafka redelivery is harmless. */}
    }
}
