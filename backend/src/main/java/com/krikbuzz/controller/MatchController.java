package com.krikbuzz.controller;

import com.krikbuzz.model.Ball;
import com.krikbuzz.repo.BallRepository;
import com.krikbuzz.service.ScoreService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final BallRepository balls;
    private final ScoreService scores;
    public MatchController(BallRepository balls, ScoreService scores) { this.balls = balls; this.scores = scores; }

    @GetMapping
    public List<Map<String, Object>> all() { return List.of(scores.scoreboard("demo")); }

    @GetMapping("/{matchId}")
    public Map<String, Object> one(@PathVariable String matchId) { return scores.scoreboard(matchId); }

    @GetMapping("/{matchId}/balls")
    public List<Ball> feed(@PathVariable String matchId, @RequestParam(defaultValue = "0") long since) {
        return balls.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, Math.max(0, since));
    }
}
