package com.jackpotservice.data.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "jackpot_contributions",
        indexes = {
                @Index(name = "idx_contrib_jackpot_created", columnList = "jackpot_id,created_at")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_contribution_bet", columnNames = {"bet_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JackpotContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="bet_id", nullable=false)
    private Long betId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jackpot_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_contrib_jackpot"))
    private Jackpot jackpot;

    @Column(name = "stake_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal stakeAmount;

    @Column(name = "contribution_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal contributionAmount;

    @Column(name = "current_jackpot_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentJackpotAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
