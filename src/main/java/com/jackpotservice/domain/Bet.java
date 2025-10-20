package com.jackpotservice.domain;

import java.math.BigDecimal;

public record Bet(Long userId, Long jackpotId, BigDecimal amount) {}
