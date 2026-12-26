package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="predictions", uniqueConstraints=@UniqueConstraint(columnNames={"match_id","user_id"}))
public class Prediction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String matchId; private Long userId; private String predictedOutcome;
    private Integer points=0; private LocalDateTime createdAt=LocalDateTime.now();
    public Long getId(){return id;} public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public String getPredictedOutcome(){return predictedOutcome;} public void setPredictedOutcome(String v){predictedOutcome=v;}
    public Integer getPoints(){return points;} public void setPoints(Integer v){points=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
