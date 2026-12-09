package com.btfd.ledger;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;
@Configuration
public class KafkaConfig {
    @Bean NewTopic events(){return TopicBuilder.name("btfd.v6.banking-events").partitions(3).replicas(1).build();}
    @Bean NewTopic ledgerDlt(){return TopicBuilder.name("btfd.v6.ledger.DLT").partitions(3).replicas(1).build();}
    @Bean DefaultErrorHandler errorHandler(KafkaTemplate<String,String> kafka){
        var recoverer=new DeadLetterPublishingRecoverer(kafka,(record,ex)->new TopicPartition("btfd.v6.ledger.DLT",record.partition()));
        recoverer.setFailIfSendResultIsError(true);return new DefaultErrorHandler(recoverer,new FixedBackOff(1000L,3L));
    }
}
