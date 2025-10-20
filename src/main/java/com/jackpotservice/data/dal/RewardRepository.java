package com.jackpotservice.data.dal;

import com.jackpotservice.data.model.Reward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RewardRepository extends JpaRepository<Reward, Long> {
    Optional<Reward> findByBetId(Long betId);
}
