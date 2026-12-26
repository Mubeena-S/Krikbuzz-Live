package com.krikbuzz.service;

import com.krikbuzz.repo.BallRepository;
import org.springframework.stereotype.Service;

@Service
public class PredictionLockService {
    private final BallRepository balls;
    public PredictionLockService(BallRepository balls) { this.balls = balls; }

    /** Predictions stay open until the first delivery is recorded. The demo waits 30s before ball one. */
    public boolean isLocked(String matchId) {
        return balls.findTopByMatchIdOrderBySeqDesc(matchId).isPresent();
    }
}
