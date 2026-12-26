package com.krikbuzz.model;

import jakarta.persistence.*;

@Entity
@Table(name="match_state")
public class MatchState {
    @Id private String matchId;
    private String teamA = "India";
    private String teamB = "Australia";
    private String venue = "Krikbuzz Arena";
    private String status = "LIVE";
    private int innings = 1;
    private int target = 0;
    public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public String getTeamA(){return teamA;} public void setTeamA(String v){teamA=v;}
    public String getTeamB(){return teamB;} public void setTeamB(String v){teamB=v;}
    public String getVenue(){return venue;} public void setVenue(String v){venue=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public int getInnings(){return innings;} public void setInnings(int v){innings=v;}
    public int getTarget(){return target;} public void setTarget(int v){target=v;}
}
