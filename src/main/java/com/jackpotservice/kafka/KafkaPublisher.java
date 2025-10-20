package com.jackpotservice.kafka;

import com.jackpotservice.domain.Bet;
import com.jackpotservice.kafka.model.EntityKafkaModel;
import com.jackpotservice.kafka.model.EventType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaPublisher {
    @Value("${app.topics.bets}") private String betsTopic;
    private final KafkaTemplate<String, EntityKafkaModel> kafkaTemplate;

    public KafkaPublisher(KafkaTemplate<String, EntityKafkaModel> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(EventType eventType, Bet bet) {
        var event = EntityKafkaModel.of(eventType, bet);
        kafkaTemplate.send(betsTopic, String.valueOf(bet.jackpotId()), event);
    }
}
