package com.jackpotservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "contribution.variable")
@Getter
@Setter
public class ContributionProperties {
    private BigDecimal start;
    private BigDecimal decrease;
    private BigDecimal min;
}
