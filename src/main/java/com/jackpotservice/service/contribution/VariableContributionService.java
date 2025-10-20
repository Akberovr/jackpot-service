package com.jackpotservice.service.contribution;

import com.jackpotservice.config.ContributionProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class VariableContributionService implements ContributionService {

    private final ContributionProperties props;

    @Override
    public BigDecimal compute(BigDecimal stake, BigDecimal initialPool, BigDecimal currentPool) {
        if (stake == null) return BigDecimal.ZERO;
        BigDecimal base = (initialPool == null || initialPool.signum() == 0) ? BigDecimal.ONE : initialPool;
        BigDecimal growth = (currentPool == null ? BigDecimal.ZERO : currentPool).subtract(initialPool == null ? BigDecimal.ZERO : initialPool);
        if (growth.signum() < 0) growth = BigDecimal.ZERO;

        BigDecimal factor = growth.divide(base, 6, RoundingMode.HALF_UP);
        BigDecimal percent = props.getStart().subtract(props.getDecrease().multiply(factor));
        if (percent.compareTo(props.getMin()) < 0) percent = props.getMin();

        return stake.multiply(percent);
    }
}
