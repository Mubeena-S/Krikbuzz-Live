package com.krikbuzz.controller;

import com.krikbuzz.service.PredictionScoringService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminScoringController {
    private final PredictionScoringService scoring;
    public AdminScoringController(PredictionScoringService scoring){this.scoring=scoring;}
    public record ResultRequest(@NotBlank String winner){}
    @PostMapping("/matches/{matchId}/result")
    public Map<String,Object> result(@PathVariable String matchId,@Valid @RequestBody ResultRequest r){
        return Map.of("matchId",matchId,"winner",r.winner(),"predictionsScored",scoring.scoreWinnerPredictions(matchId,r.winner()));
    }
}
