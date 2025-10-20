package com.jackpotservice.service.bet;

import com.jackpotservice.data.dal.BetRepository;
import com.jackpotservice.data.dal.JackpotContributionRepository;
import com.jackpotservice.data.dal.JackpotRepository;
import com.jackpotservice.data.model.BetEntity;
import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.JackpotContribution;
import com.jackpotservice.domain.Bet;
import com.jackpotservice.kafka.KafkaPublisher;
import com.jackpotservice.kafka.model.EventType;
import com.jackpotservice.rest.dto.BetResponse;
import com.jackpotservice.rest.error.JackpotNotFoundException;
import com.jackpotservice.service.contribution.ContributionFactory;
import com.jackpotservice.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaBetService implements BetService {

    private static final int MAX_RETRIES = 5;

    private final KafkaPublisher kafkaPublisher;
    private final JackpotRepository jackpotRepository;
    private final BetRepository betRepository;
    private final JackpotContributionRepository jackpotContributionRepository;
    private final ContributionFactory contributionFactory;
    private final MoneyUtil moneyUtil;

    @Override
    public BetResponse placeBet(Bet bet) {
        jackpotRepository.findById(bet.jackpotId())
                .orElseThrow(() -> new JackpotNotFoundException(bet.jackpotId()));
        kafkaPublisher.publish(EventType.PLACE_BET_EVENT, bet);
        return BetResponse.builder().status("PLACE_BET_SUCCESS").build();
    }

    @Override
    @Transactional
    public void processBet(Bet bet) {
        var jackpot = loadJackpot(bet.jackpotId());
        var betEntity = saveBetEntity(bet, jackpot);
        var stake = moneyUtil.scale(bet.amount());
        var contribution = computeContribution(jackpot, stake);

        jackpot = updateJackpotPool(jackpot, contribution, bet.jackpotId());
        saveContribution(betEntity, bet, jackpot, stake, contribution);
    }

    private Jackpot loadJackpot(Long jackpotId) {
        return jackpotRepository.findById(jackpotId)
                .orElseThrow(() -> new JackpotNotFoundException(jackpotId));
    }

    private BetEntity saveBetEntity(Bet bet, Jackpot jackpot) {
        BetEntity entity = BetEntity.builder()
                .betAmount(moneyUtil.scale(bet.amount()))
                .jackpot(jackpot)
                .userId(bet.userId())
                .createdAt(Instant.now())
                .build();
        return betRepository.save(entity);
    }

    private BigDecimal computeContribution(Jackpot jackpot, BigDecimal stake) {
        var service = contributionFactory.getStrategy(jackpot.getContributionType());
        BigDecimal contribution = service.compute(stake, jackpot.getInitialPool(), jackpot.getPoolAmount());
        return moneyUtil.scale(contribution);
    }

    private Jackpot updateJackpotPool(Jackpot jackpot, BigDecimal contribution, Long jackpotId) {
        int attempts = 0;
        while (attempts < MAX_RETRIES) {
            attempts++;
            try {
                var updatedPoolAmount = moneyUtil.scale(jackpot.getPoolAmount().add(contribution));
                jackpot.setPoolAmount(updatedPoolAmount);
                jackpotRepository.saveAndFlush(jackpot);
                return jackpot;
            } catch (ObjectOptimisticLockingFailureException ex) {
                log.warn("Optimistic lock retry {} for jackpot {}", attempts, jackpot.getJackpotId());
                jackpot = loadJackpot(jackpotId);
            }
        }
        throw new IllegalStateException("Failed to update jackpot pool after retries");
    }

    private void saveContribution(BetEntity betEntity,
                                     Bet bet,
                                     Jackpot jackpot,
                                     BigDecimal stake,
                                     BigDecimal contribution) {
        var jc = JackpotContribution.builder()
                .betId(betEntity.getId())
                .userId(bet.userId())
                .jackpot(jackpot)
                .stakeAmount(stake)
                .contributionAmount(contribution)
                .currentJackpotAmount(jackpot.getPoolAmount())
                .createdAt(Instant.now())
                .build();
        try {
            jackpotContributionRepository.save(jc);
            log.info("Contributed bet={} jackpot={} stake={} contrib={} newPool={}",
                    betEntity.getId(), bet.jackpotId(), stake, contribution, jackpot.getPoolAmount());
        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate contribution for betId={} ignored.", betEntity.getId());
        }
    }
}
