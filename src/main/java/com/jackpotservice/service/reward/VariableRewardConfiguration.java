package com.jackpotservice.service.reward;

import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class VariableRewardConfiguration implements RewardConfiguration {
    @Override
    public BigDecimal probability(Jackpot jackpot) {
        BigDecimal min = jackpot.getMinChance() == null ? BigDecimal.ZERO : jackpot.getMinChance();
        BigDecimal cap = jackpot.getCapPool();
        BigDecimal current = jackpot.getPoolAmount();
        BigDecimal initial = jackpot.getInitialPool();

        if (cap != null && current.compareTo(cap) >= 0) {
            return BigDecimal.ONE;
        }
        if (cap == null || cap.compareTo(initial) <= 0) {
            return min;
        }
        BigDecimal growth = current.subtract(initial);
        if (growth.signum() < 0) growth = BigDecimal.ZERO;

        BigDecimal span = cap.subtract(initial);
        BigDecimal ratio = growth.divide(span, 8, RoundingMode.HALF_UP);
        if (ratio.compareTo(BigDecimal.ONE) > 0) ratio = BigDecimal.ONE;

        BigDecimal dynamic = min.add((BigDecimal.ONE.subtract(min)).multiply(ratio));
        return dynamic.setScale(5, RoundingMode.HALF_UP);
    }

    @Override
    public String name() {
        return RewardType.VARIABLE_CHANCE.name();
    }
}
