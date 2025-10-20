package com.jackpotservice.kafka;

import com.jackpotservice.kafka.model.EntityKafkaModel;
import com.jackpotservice.kafka.model.EventType;
import com.jackpotservice.service.bet.BetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumer {

    private final BetService betService;
    private final DeadLetterPublisher deadLetterPublisher;

    @Value("${app.topics.bets}") private String betsTopic;


    @KafkaListener(
            topics = "${app.topics.bets}",
            groupId = "jackpot-consumer-group"
    )
    public void consume(ConsumerRecord<String, EntityKafkaModel> record) {
        var message = record.value();
        if (message == null) {
            log.warn("Null message offset={} partition={}", record.offset(), record.partition());
            return;
        }

        try {
            if (message.type() != EventType.PLACE_BET_EVENT) {
                log.debug("Ignored event type={} version={}", message.type(), message.version());
                return;
            }
            log.info("Processing bet event jackpotId={} userId={}",
                    message.data().jackpotId(), message.data().userId());
            betService.processBet(message.data());
        } catch (Exception ex) {
            log.error("Failed processing bet event topic={} offset={} reason={}",
                    betsTopic, record.offset(), ex.getMessage(), ex);
            deadLetterPublisher.send(message, ex.getMessage());
        }
    }
}
