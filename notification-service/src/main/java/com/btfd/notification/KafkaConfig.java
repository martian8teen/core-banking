package com.btfd.notification;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;
@Configuration
public class KafkaConfig {
    @Bean NewTopic bankingEvents(){return TopicBuilder.name("btfd.v6.banking-events").partitions(3).replicas(1).build();}
    @Bean NewTopic deadLetters(){return TopicBuilder.name("btfd.v6.banking-events.DLT").partitions(3).replicas(1).build();}
    @Bean DefaultErrorHandler errorHandler(KafkaTemplate<String,String> template){
        var recoverer=new DeadLetterPublishingRecoverer(template);recoverer.setFailIfSendResultIsError(true);
        return new DefaultErrorHandler(recoverer,new FixedBackOff(1000L,3L));
    }
}
