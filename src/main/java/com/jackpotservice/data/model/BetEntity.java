package com.jackpotservice.data.model;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;



@Entity
@Table(name = "bets", indexes = {
        @Index(name = "idx_bet_jackpot", columnList = "jackpot_id"),
        @Index(name = "idx_bet_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BetEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "jackpot_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_bet_jackpot")
    )
    private Jackpot jackpot;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal betAmount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
