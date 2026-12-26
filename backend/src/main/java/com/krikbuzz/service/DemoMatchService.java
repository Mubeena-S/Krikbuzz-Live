package com.krikbuzz.service;

import com.krikbuzz.model.Ball;
import com.krikbuzz.repo.BallRepository;
import com.krikbuzz.ws.MatchWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class DemoMatchService {
    private final BallRepository balls;
    private final MatchWebSocketHandler ws;
    private final AiService ai;
    private volatile long demoSeq;
    @Value("${app.demo.enabled:true}") private boolean enabled;

    public DemoMatchService(BallRepository balls, MatchWebSocketHandler ws, AiService ai) {
        this.balls = balls;
        this.ws = ws;
        this.ai = ai;
        this.demoSeq = balls.findTopByMatchIdOrderBySeqDesc("demo").map(Ball::getSeq).orElse(0L);
    }

    @Scheduled(fixedDelay = 3000, initialDelayString = "${app.demo.initial-delay-ms:30000}")
    public void scheduledBall() {
        if (enabled) nextBall("demo");
    }

    public synchronized Ball nextBall(String matchId) {
        long seq = balls.findTopByMatchIdOrderBySeqDesc(matchId).map(Ball::getSeq).orElse(0L) + 1;
        if ("demo".equals(matchId)) demoSeq = Math.max(demoSeq, seq);
        int runs = ThreadLocalRandom.current().nextInt(0, 7);
        boolean wicket = runs == 5;
        int legalBall = (int) ((seq - 1) % 6) + 1;
        int over = (int) ((seq - 1) / 6);
        String line = wicket ? "OUT! A wicket falls." : runs == 0 ? "Dot ball. The bowler keeps it tight."
                : runs == 6 ? "SIX! Sent over the boundary." : runs == 4 ? "FOUR! Finds the gap."
                : runs + " run(s), the batters rotate the strike.";
        Ball ball = new Ball();
        ball.setMatchId(matchId); ball.setSeq(seq); ball.setOverNumber(over);
        ball.setBallNumber(legalBall); ball.setRuns(wicket ? 0 : runs);
        ball.setWicket(wicket); ball.setCommentary(ai.commentary(ball, line));
        Ball saved = balls.save(ball);
        ws.broadcast(saved);
        return saved;
    }
}
