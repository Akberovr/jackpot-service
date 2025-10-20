package com.jackpotservice.kafka.model;

import com.jackpotservice.domain.Bet;

import java.time.Instant;
import java.util.UUID;

public record EntityKafkaModel(
        EventType type,
        String version,
        Bet data,
        Instant createdAt,
        String correlationId
) {
    public static EntityKafkaModel of(EventType type, Bet bet) {
        return new EntityKafkaModel(type, "1.0", bet, Instant.now(), UUID.randomUUID().toString());
    }
}
