package com.jackpotservice.rest.resources;

import com.jackpotservice.rest.dto.BetRequest;
import com.jackpotservice.rest.dto.BetResponse;
import com.jackpotservice.rest.dto.EvaluationResponse;
import com.jackpotservice.service.bet.BetService;
import com.jackpotservice.service.evaluation.EvaluationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bets")
public class BetResource {

    private final BetService betService;
    private final EvaluationService evaluationService;

    public BetResource(BetService betService, EvaluationService evaluationService) {
        this.betService = betService;
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public ResponseEntity<BetResponse> placeBet(@Valid @RequestBody BetRequest request) {
        var response = betService.placeBet(request.toDomain());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{betId}/evaluate")
    public ResponseEntity<EvaluationResponse> evaluate(@PathVariable @Positive Long betId) {
        return ResponseEntity.ok(evaluationService.evaluate(betId));
    }
}
