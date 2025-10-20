package com.jackpotservice.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class MoneyUtil {
    private final int scale;
    private final RoundingMode rounding;

    public MoneyUtil(@Value("${money.scale:4}") int scale,
                     @Value("${money.rounding:DOWN}") String roundingMode) {
        this.scale = scale;
        this.rounding = RoundingMode.valueOf(roundingMode);
    }

    public BigDecimal scale(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(scale, rounding);
    }
}
