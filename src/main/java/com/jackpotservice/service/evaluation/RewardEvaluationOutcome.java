package com.jackpotservice.service.evaluation;

import java.math.BigDecimal;

public record RewardEvaluationOutcome(
        BigDecimal probability,
        BigDecimal draw,
        boolean win,
        String strategy
) {}
