package com.krikbuzz.controller;
import com.krikbuzz.service.ScoreService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/matches")
public class ScoreController {
    private final ScoreService scores;
    public ScoreController(ScoreService scores){this.scores=scores;}
    @GetMapping("/{matchId}/scoreboard")
    public Map<String,Object> scoreboard(@PathVariable String matchId){return scores.scoreboard(matchId);}
}
