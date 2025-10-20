package com.jackpotservice.service.reward;

import com.jackpotservice.data.model.Jackpot;

import java.math.BigDecimal;

public interface RewardConfiguration {
    BigDecimal probability(Jackpot jackpot);
    String name();
}
