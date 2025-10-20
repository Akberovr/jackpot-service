package com.jackpotservice.rest.dto;

import com.jackpotservice.domain.Bet;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BetRequest(
        @NotNull(message = "userId must not be null")
        Long userId,
        @NotNull(message = "jackpotId must not be null")
        Long jackpotId,
        @NotNull(message = "amount must not be null")
        @DecimalMin(value = "0.01", message = "amount must be greater than zero")
        BigDecimal amount
) {
    public Bet toDomain() {
        return new Bet(userId, jackpotId, amount);
    }
}
