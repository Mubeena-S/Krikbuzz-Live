package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String matchId; private Long userId; private String userName;
    @Column(length=1000) private String message;
    private LocalDateTime createdAt=LocalDateTime.now();
    public Long getId(){return id;} public String getMatchId(){return matchId;} public void setMatchId(String v){matchId=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public String getUserName(){return userName;} public void setUserName(String v){userName=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
