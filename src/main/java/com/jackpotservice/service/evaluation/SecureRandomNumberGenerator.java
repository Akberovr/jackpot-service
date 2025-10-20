package com.jackpotservice.service.evaluation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;

@Component
public class SecureRandomNumberGenerator implements RandomNumberGenerator {
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public BigDecimal next() {
        double nextDouble = secureRandom.nextDouble();
        return new BigDecimal(Double.toString(nextDouble)).setScale(8, RoundingMode.HALF_UP);
    }
}
