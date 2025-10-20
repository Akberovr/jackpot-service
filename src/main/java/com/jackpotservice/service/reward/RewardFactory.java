package com.jackpotservice.service.reward;

import com.jackpotservice.data.model.RewardType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RewardFactory {
    private final FixedRewardConfiguration fixedJackpotRewardConfiguration;
    private final VariableRewardConfiguration variableJackpotRewardConfiguration;

    public RewardConfiguration getConfiguration(RewardType type) {
        return switch (type) {
            case FIXED_CHANCE -> fixedJackpotRewardConfiguration;
            case VARIABLE_CHANCE -> variableJackpotRewardConfiguration;
            default -> throw new IllegalArgumentException("No strategy found for type: " + type);
        };
    }

}
