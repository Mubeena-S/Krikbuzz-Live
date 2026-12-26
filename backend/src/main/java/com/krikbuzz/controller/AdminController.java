package com.krikbuzz.controller;

import com.krikbuzz.service.DemoMatchService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final DemoMatchService simulator;
    public AdminController(DemoMatchService simulator) { this.simulator = simulator; }

    @PostMapping("/simulate/{matchId}")
    public Map<String, Object> simulate(@PathVariable String matchId) {
        var ball = simulator.nextBall(matchId);
        return Map.of("status", "ok", "matchId", matchId, "seq", ball.getSeq(), "commentary", ball.getCommentary());
    }
}
