package com.jackpotservice.service.bet;

import com.jackpotservice.data.dal.BetRepository;
import com.jackpotservice.data.dal.JackpotContributionRepository;
import com.jackpotservice.data.dal.JackpotRepository;
import com.jackpotservice.data.model.BetEntity;
import com.jackpotservice.data.model.ContributionType;
import com.jackpotservice.data.model.Jackpot;
import com.jackpotservice.data.model.JackpotContribution;
import com.jackpotservice.domain.Bet;
import com.jackpotservice.kafka.KafkaPublisher;
import com.jackpotservice.kafka.model.EventType;
import com.jackpotservice.service.contribution.ContributionFactory;
import com.jackpotservice.service.contribution.ContributionService;
import com.jackpotservice.util.MoneyUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaBetServiceTest {

    @Mock KafkaPublisher kafkaPublisher;
    @Mock JackpotRepository jackpotRepository;
    @Mock BetRepository betRepository;
    @Mock JackpotContributionRepository jackpotContributionRepository;
    @Mock ContributionFactory contributionFactory;
    @Mock ContributionService contributionService;
    @Mock MoneyUtil moneyUtil;

    KafkaBetService service;

    @BeforeEach
    void setUp() {
        service = new KafkaBetService(
                kafkaPublisher,
                jackpotRepository,
                betRepository,
                jackpotContributionRepository,
                contributionFactory,
                moneyUtil
        );
    }

    private Jackpot jackpot() {
        Jackpot j = new Jackpot();
        j.setJackpotId(1L);
        j.setInitialPool(new BigDecimal("100.0000"));
        j.setPoolAmount(new BigDecimal("100.0000"));
        j.setContributionType(ContributionType.FIXED_PERCENT);
        return j;
    }

    @Test
    void placeBetPublishesEvent() {
        Jackpot j = jackpot();
        Bet bet = new Bet(10L, j.getJackpotId(), new BigDecimal("25.00"));
        when(jackpotRepository.findById(j.getJackpotId())).thenReturn(Optional.of(j));

        var resp = service.placeBet(bet);

        assertEquals("PLACE_BET_SUCCESS", resp.status());
        verify(kafkaPublisher).publish(EventType.PLACE_BET_EVENT, bet);
        verifyNoMoreInteractions(kafkaPublisher);
    }

    @Test
    void processBetUpdatesPoolAndSavesContribution() {
        Jackpot j = jackpot();
        Bet bet = new Bet(11L, j.getJackpotId(), new BigDecimal("20.00"));

        when(jackpotRepository.findById(j.getJackpotId())).thenReturn(Optional.of(j));
        when(betRepository.save(any())).thenAnswer(a -> {
            BetEntity e = a.getArgument(0);
            e.setId(200L);
            return e;
        });
        when(contributionFactory.getStrategy(j.getContributionType())).thenReturn(contributionService);
        when(contributionService.compute(any(), any(), any())).thenReturn(new BigDecimal("1.0000"));
        when(moneyUtil.scale(any())).thenAnswer(a ->
                a.getArgument(0, BigDecimal.class).setScale(4, RoundingMode.DOWN));
        when(jackpotRepository.saveAndFlush(j)).thenReturn(j);
        when(jackpotContributionRepository.save(any(JackpotContribution.class)))
                .thenAnswer(a -> a.getArgument(0));

        service.processBet(bet);

        assertEquals(new BigDecimal("101.0000"), j.getPoolAmount());
        verify(jackpotContributionRepository).save(argThat(c ->
                c.getContributionAmount().compareTo(new BigDecimal("1.0000")) == 0 &&
                        c.getCurrentJackpotAmount().compareTo(new BigDecimal("101.0000")) == 0));
    }
}
