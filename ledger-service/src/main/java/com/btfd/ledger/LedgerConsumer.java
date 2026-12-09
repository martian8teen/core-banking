package com.btfd.ledger;
import com.btfd.common.BankingEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class LedgerConsumer {
    private final ObjectMapper json;private final LedgerService service;
    public LedgerConsumer(ObjectMapper json,LedgerService service){this.json=json;this.service=service;}
    @KafkaListener(topics="btfd.v6.banking-events") public void consume(String payload) throws Exception{service.project(json.readValue(payload,BankingEvent.class));}
}
