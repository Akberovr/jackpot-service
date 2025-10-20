package com.jackpotservice.data.dal;

import com.jackpotservice.data.model.JackpotContribution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JackpotContributionRepository extends JpaRepository<JackpotContribution,Long> {
    Optional<JackpotContribution> findByBetId(Long betId);
}
