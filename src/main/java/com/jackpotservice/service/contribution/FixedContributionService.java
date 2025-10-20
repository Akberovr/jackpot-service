package com.jackpotservice.service.contribution;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FixedContributionService implements ContributionService {
    private static final BigDecimal RATE = new BigDecimal("0.05"); // 5%
    @Override
    public BigDecimal compute(BigDecimal stake, BigDecimal initialPool, BigDecimal currentPool) {
        if (stake == null) return BigDecimal.ZERO;
        return stake.multiply(RATE).setScale(4, RoundingMode.DOWN);
    }
}
