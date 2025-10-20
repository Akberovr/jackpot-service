package com.jackpotservice.service.evaluation;

import com.jackpotservice.rest.dto.EvaluationResponse;

public interface EvaluationService {
    EvaluationResponse evaluate(Long betId);
}
