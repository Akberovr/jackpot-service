package com.jackpotservice.service.contribution;

import com.jackpotservice.data.model.ContributionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContributionFactory {
    private final FixedContributionService fixedContributionStrategy;
    private final VariableContributionService variableContributionStrategy;

    public ContributionService getStrategy(ContributionType type) {
        return switch (type) {
            case FIXED_PERCENT -> fixedContributionStrategy;
            case VARIABLE_PERCENT -> variableContributionStrategy;
            default -> throw new IllegalArgumentException("No strategy found for type: " + type);
        };
    }
}
