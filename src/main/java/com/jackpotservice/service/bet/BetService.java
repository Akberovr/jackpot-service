package com.jackpotservice.service.bet;

import com.jackpotservice.domain.Bet;
import com.jackpotservice.rest.dto.BetResponse;

public interface BetService {
    BetResponse placeBet(Bet bet);

    void processBet(Bet bet);
}
