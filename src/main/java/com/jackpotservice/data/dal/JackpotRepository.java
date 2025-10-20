package com.jackpotservice.data.dal;

import com.jackpotservice.data.model.Jackpot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotRepository extends JpaRepository<Jackpot,Long> {
    Jackpot getById(Long id);
}
