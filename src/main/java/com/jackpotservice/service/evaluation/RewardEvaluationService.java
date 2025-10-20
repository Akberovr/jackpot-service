package com.jackpotservice.service.evaluation;

import com.jackpotservice.data.dal.BetRepository;
import com.jackpotservice.data.dal.JackpotRepository;
import com.jackpotservice.data.dal.RewardRepository;
import com.jackpotservice.data.model.BetEntity;
import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.Reward;
import com.jackpotservice.rest.dto.EvaluationResponse;
import com.jackpotservice.service.reward.RewardFactory;
import com.jackpotservice.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class RewardEvaluationService implements EvaluationService {

    private final BetRepository betRepository;
    private final JackpotRepository jackpotRepository;
    private final RewardRepository rewardRepository;
    private final RewardFactory rewardFactory;
    private final RandomNumberGenerator randomNumberGenerator;
    private final MoneyUtil moneyUtil;

    @Override
    @Transactional
    public EvaluationResponse evaluate(Long betId) {
        var existing = findExistingEvaluation(betId);
        if (existing != null) return existing;

        BetEntity bet = loadBet(betId);
        Jackpot jackpot = loadJackpot(bet);

        var outcome = computeOutcome(jackpot);
        if (outcome.win()) {
            jackpot = resetJackpotPoolWithRetries(jackpot);
        }

        Reward reward = persistReward(betId, jackpot, outcome);
        return buildResponse(reward);
    }

    private EvaluationResponse findExistingEvaluation(Long betId) {
        return rewardRepository.findByBetId(betId)
                .map(this::buildResponse)
                .orElse(null);
    }

    private BetEntity loadBet(Long betId) {
        return betRepository.findById(betId)
                .orElseThrow(() -> new IllegalArgumentException("Bet not found id=" + betId));
    }

    private Jackpot loadJackpot(BetEntity bet) {
        Long jackpotId = bet.getJackpot().getJackpotId();
        return jackpotRepository.findById(jackpotId)
                .orElseThrow(() -> new IllegalArgumentException("Jackpot not found id=" + jackpotId));
    }

    private RewardEvaluationOutcome computeOutcome(Jackpot jackpot) {
        var strategyConfig = rewardFactory.getConfiguration(jackpot.getRewardType());
        BigDecimal probability = strategyConfig.probability(jackpot);
        BigDecimal draw = randomNumberGenerator.next();
        boolean win = draw.compareTo(probability) < 0 || probability.compareTo(BigDecimal.ONE) >= 0;
        return new RewardEvaluationOutcome(probability, draw, win, strategyConfig.name());
    }

    private Jackpot resetJackpotPoolWithRetries(Jackpot jackpot) {
        int attempts = 0;
        boolean reset = false;
        Long jackpotId = jackpot.getJackpotId();
        while (!reset && attempts < 5) {
            attempts++;
            try {
                jackpot.setPoolAmount(moneyUtil.scale(jackpot.getInitialPool()));
                jackpotRepository.saveAndFlush(jackpot);
                reset = true;
            } catch (ObjectOptimisticLockingFailureException e) {
                log.warn("Jackpot reset optimistic lock retry {} id={}", attempts, jackpotId);
                jackpot = jackpotRepository.findById(jackpotId)
                        .orElseThrow(() -> new IllegalArgumentException("Jackpot missing during reset id=" + jackpotId));
            }
        }
        if (!reset) {
            log.error("Failed to reset jackpot after win id={}", jackpotId);
        }
        return jackpot;
    }

    private Reward persistReward(Long betId, Jackpot jackpot, RewardEvaluationOutcome outcome) {
        var reward = Reward.builder()
                .betId(betId)
                .jackpot(jackpot)
                .won(outcome.win())
                .probability(outcome.probability())
                .draw(outcome.draw())
                .strategy(outcome.strategy())
                .poolSnapshot(jackpot.getPoolAmount())
                .createdAt(Instant.now())
                .build();
        rewardRepository.save(reward);
        log.info("Evaluated bet={} jackpot={} win={} prob={} draw={}",
                betId, jackpot.getJackpotId(), outcome.win(), outcome.probability(), outcome.draw());
        return reward;
    }

    private EvaluationResponse buildResponse(Reward reward) {
        return EvaluationResponse.builder()
                .betId(reward.getBetId())
                .jackpotId(reward.getJackpot().getJackpotId())
                .won(reward.isWon())
                .rewardAmount(BigDecimal.ZERO.toPlainString())
                .evaluatedAt(reward.getCreatedAt())
                .build();
    }
}
