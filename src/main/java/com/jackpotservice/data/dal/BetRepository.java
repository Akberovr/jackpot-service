package com.jackpotservice.data.dal;

import com.jackpotservice.data.model.BetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BetRepository extends JpaRepository<BetEntity,Long> {
}
