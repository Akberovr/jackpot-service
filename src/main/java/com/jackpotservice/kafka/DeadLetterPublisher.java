package com.jackpotservice.kafka;

import com.jackpotservice.kafka.model.EntityKafkaModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeadLetterPublisher {
    private final KafkaTemplate<String, EntityKafkaModel> template;
    private final String dlqTopic;

    public DeadLetterPublisher(KafkaTemplate<String, EntityKafkaModel> template,
                               @Value("${app.topics.bets.dlq}") String dlqTopic) {
        this.template = template;
        this.dlqTopic = dlqTopic;
    }

    public void send(EntityKafkaModel failed, String reason) {
        template.send(dlqTopic, failed.data() == null ? null : String.valueOf(failed.data().jackpotId()), failed);
    }
}
