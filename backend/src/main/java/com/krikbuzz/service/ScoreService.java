package com.krikbuzz.service;

import com.krikbuzz.model.Ball;
import com.krikbuzz.model.MatchState;
import com.krikbuzz.repo.BallRepository;
import com.krikbuzz.repo.MatchStateRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ScoreService {
    private final BallRepository balls;
    private final MatchStateRepository matches;
    public ScoreService(BallRepository balls, MatchStateRepository matches) { this.balls = balls; this.matches = matches; }

    public Map<String, Object> scoreboard(String matchId) {
        List<Ball> all = balls.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, 0);
        int runs = all.stream().mapToInt(Ball::getRuns).sum();
        int wickets = (int) all.stream().filter(Ball::isWicket).count();
        long legal = all.size();
        long seq = all.isEmpty() ? 0 : all.get(all.size() - 1).getSeq();
        double runRate = legal == 0 ? 0.0 : Math.round((runs / (legal / 6.0)) * 100.0) / 100.0;
        MatchState state = matches.findById(matchId).orElseGet(() -> {
            MatchState m = new MatchState(); m.setMatchId(matchId); return m;
        });
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", matchId); out.put("matchId", matchId);
        out.put("teamA", state.getTeamA()); out.put("teamB", state.getTeamB());
        out.put("status", state.getStatus()); out.put("innings", state.getInnings());
        out.put("score", runs + "/" + wickets); out.put("runs", runs); out.put("wickets", wickets);
        out.put("legalBalls", legal); out.put("overs", (legal / 6) + "." + (legal % 6));
        out.put("runRate", runRate); out.put("seq", seq); out.put("venue", state.getVenue());
        return out;
    }
}
