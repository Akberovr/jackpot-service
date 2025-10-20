package com.jackpotservice.data.model;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "rewards",
        uniqueConstraints = @UniqueConstraint(name = "uk_reward_bet", columnNames = "bet_id"),
        indexes = {
                @Index(name = "idx_reward_jackpot", columnList = "jackpot_id"),
                @Index(name = "idx_reward_created", columnList = "created_at")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="bet_id", nullable = false)
    private Long betId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="jackpot_id", nullable = false,
            foreignKey = @ForeignKey(name="fk_reward_jackpot"))
    private Jackpot jackpot;

    @Column(name="won", nullable = false)
    private boolean won;

    @Column(name="probability", nullable = false, precision = 8, scale = 5)
    private BigDecimal probability;

    @Column(name="draw", nullable = false, precision = 8, scale = 5)
    private BigDecimal draw;

    @Column(name="strategy", nullable = false, length = 40)
    private String strategy;

    @Column(name="pool_snapshot", nullable = false, precision = 19, scale = 4)
    private BigDecimal poolSnapshot;

    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

}
