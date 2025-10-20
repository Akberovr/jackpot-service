package com.jackpotservice.data.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "jackpots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Jackpot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "jackpot_id", nullable = false, updatable = false)
    private Long jackpotId;

    @Column(name = "initial_pool", nullable = false, precision = 19, scale = 4)
    private BigDecimal initialPool;

    @Column(name = "pool_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal poolAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "contribution_type", nullable = false)
    private ContributionType contributionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false)
    private RewardType rewardType = RewardType.FIXED_CHANCE;

    @Column(name = "fixed_chance", precision = 6, scale = 5)
    private BigDecimal fixedChance;

    @Column(name = "min_chance", precision = 6, scale = 5)
    private BigDecimal minChance;

    @Column(name = "cap_pool", precision = 19, scale = 4)
    private BigDecimal capPool;

    @Version
    private Long version;

}