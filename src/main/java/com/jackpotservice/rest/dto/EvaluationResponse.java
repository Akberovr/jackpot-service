package com.jackpotservice.rest.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record EvaluationResponse(
        boolean won,
        Long betId,
        Long jackpotId,
        String rewardAmount,
        Instant evaluatedAt
) {
}
