package com.jackpotservice.service.contribution;

import java.math.BigDecimal;

public interface ContributionService {
    BigDecimal compute(BigDecimal stake, BigDecimal initialPool, BigDecimal currentPool);
}
