package com.krikbuzz.service;

import com.krikbuzz.model.Prediction;
import com.krikbuzz.repo.PredictionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PredictionScoringService {
    private final PredictionRepository predictions;
    public PredictionScoringService(PredictionRepository predictions){this.predictions=predictions;}
    @Transactional
    public int scoreWinnerPredictions(String matchId,String actualWinner){
        List<Prediction> list=predictions.findByMatchIdOrderByPointsDesc(matchId);
        int updated=0;
        for(Prediction p:list){
            p.setPoints(p.getPredictedOutcome().equalsIgnoreCase(actualWinner)?10:0);
            predictions.save(p); updated++;
        }
        return updated;
    }
}
