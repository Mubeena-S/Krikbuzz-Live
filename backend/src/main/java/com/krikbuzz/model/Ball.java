package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="match_balls", uniqueConstraints=@UniqueConstraint(columnNames={"match_id","seq"}))
public class Ball {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String matchId;
    private long seq;
    private int overNumber;
    private int ballNumber;
    private int runs;
    private boolean wicket;
    @Column(length=500) private String commentary;
    private LocalDateTime createdAt=LocalDateTime.now();

    public Long getId(){return id;} public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public long getSeq(){return seq;} public void setSeq(long v){seq=v;}
    public int getOverNumber(){return overNumber;} public void setOverNumber(int v){overNumber=v;}
    public int getBallNumber(){return ballNumber;} public void setBallNumber(int v){ballNumber=v;}
    public int getRuns(){return runs;} public void setRuns(int v){runs=v;}
    public boolean isWicket(){return wicket;} public void setWicket(boolean v){wicket=v;}
    public String getCommentary(){return commentary;} public void setCommentary(String v){commentary=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
