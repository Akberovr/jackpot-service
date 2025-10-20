package com.jackpotservice.service.contribution;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FixedContributionServiceTest {

    private final FixedContributionService service = new FixedContributionService();

    @Test
    void returnsZeroWhenStakeNull() {
        assertEquals(BigDecimal.ZERO, service.compute(null, null, null));
    }

    @Test
    void computesFivePercentScaledDown() {
        BigDecimal result = service.compute(new BigDecimal("10"), null, null);
        assertEquals(new BigDecimal("0.5000"), result);
    }

    @Test
    void roundsDownToFourDecimals() {
        BigDecimal result = service.compute(new BigDecimal("1.9999"), null, null);
        assertEquals(new BigDecimal("0.0999"), result);
    }

    @Test
    void largeAmount() {
        BigDecimal result = service.compute(new BigDecimal("123456.7890"), null, null);
        assertEquals(new BigDecimal("6172.8394"), result);
    }
}
