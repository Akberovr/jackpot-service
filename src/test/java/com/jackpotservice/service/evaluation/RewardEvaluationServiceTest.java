package com.jackpotservice.service.evaluation;

import com.jackpotservice.data.dal.BetRepository;
import com.jackpotservice.data.dal.JackpotRepository;
import com.jackpotservice.data.dal.RewardRepository;
import com.jackpotservice.data.model.BetEntity;
import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.Reward;
import com.jackpotservice.data.model.RewardType;
import com.jackpotservice.rest.dto.EvaluationResponse;
import com.jackpotservice.service.reward.RewardConfiguration;
import com.jackpotservice.service.reward.RewardFactory;
import com.jackpotservice.util.MoneyUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardEvaluationServiceTest {

    @Mock BetRepository betRepository;
    @Mock JackpotRepository jackpotRepository;
    @Mock RewardRepository rewardRepository;
    @Mock RewardFactory rewardFactory;
    @Mock RandomNumberGenerator randomNumberGenerator;
    @Mock MoneyUtil moneyUtil;
    @Mock RewardConfiguration strategyConfig;

    private RewardEvaluationService service() {
        return new RewardEvaluationService(
                betRepository,
                jackpotRepository,
                rewardRepository,
                rewardFactory,
                randomNumberGenerator,
                moneyUtil
        );
    }

    private Jackpot jackpot(Long id, BigDecimal init, BigDecimal pool) {
        Jackpot j = new Jackpot();
        j.setJackpotId(id);
        j.setInitialPool(init);
        j.setPoolAmount(pool);
        j.setContributionType(null);
        j.setRewardType(RewardType.FIXED_CHANCE);
        return j;
    }

    private BetEntity bet(Long betId, Jackpot jackpot) {
        BetEntity b = new BetEntity();
        b.setId(betId);
        b.setUserId(10L);
        b.setBetAmount(new BigDecimal("5.0000"));
        b.setCreatedAt(Instant.now());
        b.setJackpot(jackpot);
        return b;
    }

    @Test
    void returnsExistingEvaluationIfPresent() {
        Reward existing = Reward.builder()
                .id(1L)
                .betId(5L)
                .jackpot(jackpot(7L, bd("100.0000"), bd("150.0000")))
                .won(false)
                .probability(bd("0.1234"))
                .draw(bd("0.5678"))
                .strategy("X")
                .poolSnapshot(bd("150.0000"))
                .createdAt(Instant.now())
                .build();

        when(rewardRepository.findByBetId(5L)).thenReturn(Optional.of(existing));

        EvaluationResponse resp = service().evaluate(5L);

        assertEquals(5L, resp.betId());
        verifyNoInteractions(betRepository, jackpotRepository, rewardFactory, randomNumberGenerator, moneyUtil);
    }

    @Test
    void betNotFoundThrows() {
        when(rewardRepository.findByBetId(9L)).thenReturn(Optional.empty());
        when(betRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service().evaluate(9L));
    }

    @Test
    void jackpotNotFoundThrows() {
        Jackpot j = jackpot(3L, bd("100.0000"), bd("120.0000"));
        BetEntity bet = bet(11L, j);
        when(rewardRepository.findByBetId(11L)).thenReturn(Optional.empty());
        when(betRepository.findById(11L)).thenReturn(Optional.of(bet));
        when(jackpotRepository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service().evaluate(11L));
    }

    @Test
    void losingEvaluationDoesNotResetPool() {
        Jackpot j = jackpot(4L, bd("100.0000"), bd("140.0000"));
        BetEntity b = bet(15L, j);

        when(rewardRepository.findByBetId(15L)).thenReturn(Optional.empty());
        when(betRepository.findById(15L)).thenReturn(Optional.of(b));
        when(jackpotRepository.findById(4L)).thenReturn(Optional.of(j));
        when(rewardFactory.getConfiguration(j.getRewardType())).thenReturn(strategyConfig);
        when(strategyConfig.probability(j)).thenReturn(bd("0.10"));
        when(strategyConfig.name()).thenReturn("FIXED");
        when(randomNumberGenerator.next()).thenReturn(bd("0.50")); // > prob => lose
        when(rewardRepository.save(any())).thenAnswer(a -> a.getArgument(0));

        EvaluationResponse resp = service().evaluate(15L);

        assertFalse(resp.won());
        assertEquals("140.0000", resp.rewardAmount());
        verify(jackpotRepository, never()).saveAndFlush(any());
        verify(moneyUtil, never()).scale(any());
    }

    @Test
    void winningEvaluationResetsPoolAndSavesReward() {
        Jackpot j = jackpot(6L, bd("100.0000"), bd("180.0000"));
        BetEntity b = bet(21L, j);

        when(rewardRepository.findByBetId(21L)).thenReturn(Optional.empty());
        when(betRepository.findById(21L)).thenReturn(Optional.of(b));
        when(jackpotRepository.findById(6L)).thenReturn(Optional.of(j));
        when(rewardFactory.getConfiguration(j.getRewardType())).thenReturn(strategyConfig);
        when(strategyConfig.probability(j)).thenReturn(bd("0.25"));
        when(strategyConfig.name()).thenReturn("FIXED");
        when(randomNumberGenerator.next()).thenReturn(bd("0.10")); // win
        when(moneyUtil.scale(bd("100.0000"))).thenReturn(bd("100.0000"));
        when(jackpotRepository.saveAndFlush(j)).thenReturn(j);
        when(rewardRepository.save(any())).thenAnswer(a -> a.getArgument(0));

        EvaluationResponse resp = service().evaluate(21L);

        assertTrue(resp.won());
        assertEquals("100.0000", resp.rewardAmount()); // pool reset before building response
        assertEquals(bd("100.0000"), j.getPoolAmount());

        verify(jackpotRepository).saveAndFlush(j);
        verify(moneyUtil).scale(bd("100.0000"));
    }

    @Test
    void winningEvaluationRetriesOnOptimisticLock() {
        Jackpot j = jackpot(8L, bd("100.0000"), bd("300.0000"));
        BetEntity b = bet(31L, j);

        when(rewardRepository.findByBetId(31L)).thenReturn(Optional.empty());
        when(betRepository.findById(31L)).thenReturn(Optional.of(b));
        when(jackpotRepository.findById(8L)).thenReturn(Optional.of(j)); // initial load
        when(rewardFactory.getConfiguration(j.getRewardType())).thenReturn(strategyConfig);
        when(strategyConfig.probability(j)).thenReturn(bd("0.90"));
        when(strategyConfig.name()).thenReturn("FIXED");
        when(randomNumberGenerator.next()).thenReturn(bd("0.10")); // win
        when(moneyUtil.scale(bd("100.0000"))).thenReturn(bd("100.0000"));

        // First save fails, second succeeds
        when(jackpotRepository.saveAndFlush(j))
                .thenThrow(new ObjectOptimisticLockingFailureException(Jackpot.class, 8L))
                .thenReturn(j);

        // After failure service reloads jackpot
        when(jackpotRepository.findById(8L)).thenReturn(Optional.of(j));

        when(rewardRepository.save(any())).thenAnswer(a -> a.getArgument(0));

        EvaluationResponse resp = service().evaluate(31L);

        assertTrue(resp.won());
        assertEquals("100.0000", resp.rewardAmount());

        InOrder order = inOrder(jackpotRepository);
        order.verify(jackpotRepository).findById(8L);       // initial
        order.verify(jackpotRepository).saveAndFlush(j);    // fails
        order.verify(jackpotRepository).findById(8L);       // reload
        order.verify(jackpotRepository).saveAndFlush(j);    // succeeds
    }

    private BigDecimal bd(String v) { return new BigDecimal(v).setScale(4, RoundingMode.DOWN); }
}
