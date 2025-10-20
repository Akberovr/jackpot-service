package com.jackpotservice.service.reward;

import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FixedRewardConfiguration implements RewardConfiguration {
    @Override
    public BigDecimal probability(Jackpot jackpot) {
        return jackpot.getFixedChance() == null ? BigDecimal.ZERO : jackpot.getFixedChance();
    }
    @Override
    public String name() {
        return RewardType.FIXED_CHANCE.name();
    }
}
