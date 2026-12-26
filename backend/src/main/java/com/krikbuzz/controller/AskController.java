package com.krikbuzz.controller;
import com.krikbuzz.service.AiService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
public class AskController {
    private final AiService ai;
    public AskController(AiService ai){this.ai=ai;}
    public record AskRequest(String matchId,String question){}
    @PostMapping("/api/ask")
    public Map<String,String> ask(@RequestBody AskRequest r){
        return ai.ask(r.matchId()==null?"demo":r.matchId(),r.question()==null?"":r.question());
    }
}
