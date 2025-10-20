package com.jackpotservice.service.contribution;

import com.jackpotservice.config.ContributionProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class VariableContributionServiceTest {

    @Mock
    ContributionProperties props;

    private BigDecimal bd(String v) { return new BigDecimal(v); }

    @Test
    void returnsZeroWhenStakeNull() {
        VariableContributionService service =
                new VariableContributionService(mock(ContributionProperties.class));
        assertEquals(BigDecimal.ZERO, service.compute(null, bd("100"), bd("100")));
    }

    @Test
    void noGrowthUsesStartPercent() {
        when(props.getStart()).thenReturn(new BigDecimal("0.10"));
        when(props.getDecrease()).thenReturn(new BigDecimal("0.002"));
        when(props.getMin()).thenReturn(new BigDecimal("0.01"));
        var service = new VariableContributionService(props);

        var result = service.compute(bd("100"), bd("100"), bd("100"));
        assertEquals(0, result.compareTo(bd("10.00")));
    }

    @Test
    void positiveGrowthDecreasesPercent() {
        when(props.getStart()).thenReturn(new BigDecimal("0.10"));
        when(props.getDecrease()).thenReturn(new BigDecimal("0.002"));
        when(props.getMin()).thenReturn(new BigDecimal("0.01"));
        var service = new VariableContributionService(props);

        var result = service.compute(bd("100"), bd("100"), bd("200"));
        assertEquals(0, result.compareTo(bd("9.800")));
    }

    @Test
    void largeGrowthFloorsAtMin() {
        when(props.getStart()).thenReturn(new BigDecimal("0.10"));
        when(props.getDecrease()).thenReturn(new BigDecimal("0.002"));
        when(props.getMin()).thenReturn(new BigDecimal("0.01"));
        var service = new VariableContributionService(props);

        var result = service.compute(bd("100"), bd("100"), bd("4700"));
        assertEquals(0, result.compareTo(bd("1.00")));
    }

    @Test
    void negativeGrowthClampedToZero() {
        when(props.getStart()).thenReturn(new BigDecimal("0.10"));
        when(props.getDecrease()).thenReturn(new BigDecimal("0.002"));
        when(props.getMin()).thenReturn(new BigDecimal("0.01"));
        var service = new VariableContributionService(props);

        var result = service.compute(bd("50"), bd("100"), bd("80"));
        assertEquals(0, result.compareTo(bd("5.00")));
    }

    @Test
    void nullInitialAndCurrentPoolsUseDefaults() {
        when(props.getStart()).thenReturn(new BigDecimal("0.10"));
        when(props.getDecrease()).thenReturn(new BigDecimal("0.002"));
        when(props.getMin()).thenReturn(new BigDecimal("0.01"));
        var service = new VariableContributionService(props);

        var result = service.compute(bd("20"), null, null);
        assertEquals(0, result.compareTo(bd("2.00")));
    }
}
