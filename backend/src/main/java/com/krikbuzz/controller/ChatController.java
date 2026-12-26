package com.krikbuzz.controller;

import com.krikbuzz.model.ChatMessage;
import com.krikbuzz.repo.ChatRepository;
import com.krikbuzz.repo.UserRepository;
import com.krikbuzz.service.AiService;
import com.krikbuzz.ws.MatchWebSocketHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatRepository chats; private final UserRepository users;
    private final AiService ai; private final MatchWebSocketHandler ws;
    public ChatController(ChatRepository chats, UserRepository users, AiService ai, MatchWebSocketHandler ws) {
        this.chats = chats; this.users = users; this.ai = ai; this.ws = ws;
    }
    public record ChatRequest(@NotBlank String matchId, @NotBlank @Size(max=500) String message) {}

    @GetMapping("/{matchId}")
    public List<ChatMessage> history(@PathVariable String matchId) {
        List<ChatMessage> list = chats.findTop50ByMatchIdOrderByCreatedAtDesc(matchId);
        Collections.reverse(list); return list;
    }

    @PostMapping
    public ResponseEntity<?> send(@Valid @RequestBody ChatRequest request, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body(Map.of("message", "Login required"));
        var user = users.findByEmail(auth.getName()).orElseThrow();
        if (chats.countByUserIdAndCreatedAtAfter(user.getId(), LocalDateTime.now().minusSeconds(10)) >= 5)
            return ResponseEntity.status(429).body(Map.of("message", "Please slow down and try again in a few seconds"));
        String message = request.message().trim();
        if (ai.moderate(message)) return ResponseEntity.status(422).body(Map.of("message", "Message blocked by chat moderation"));
        ChatMessage chat = new ChatMessage(); chat.setMatchId(request.matchId());
        chat.setUserId(user.getId()); chat.setUserName(user.getName()); chat.setMessage(message);
        ChatMessage saved = chats.save(chat); ws.broadcastChat(saved);
        return ResponseEntity.status(201).body(saved);
    }
}
