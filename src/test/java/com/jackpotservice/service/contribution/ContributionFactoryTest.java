package com.jackpotservice.service.contribution;

import com.jackpotservice.data.model.ContributionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class ContributionFactoryTest {

    @Mock
    FixedContributionService fixedContributionService;

    @Mock
    VariableContributionService variableContributionService;

    ContributionFactory factory;

    @BeforeEach
    void setUp() {
        factory = new ContributionFactory(fixedContributionService, variableContributionService);
    }

    @Test
    void returnsFixedStrategyForFixedPercent() {
        var strategy = factory.getStrategy(ContributionType.FIXED_PERCENT);
        assertSame(fixedContributionService, strategy);
    }

    @Test
    void returnsVariableStrategyForVariablePercent() {
        var strategy = factory.getStrategy(ContributionType.VARIABLE_PERCENT);
        assertSame(variableContributionService, strategy);
    }
}
