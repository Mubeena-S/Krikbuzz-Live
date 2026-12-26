package com.krikbuzz.controller;

import com.krikbuzz.model.Prediction;
import com.krikbuzz.repo.PredictionRepository;
import com.krikbuzz.repo.UserRepository;
import com.krikbuzz.service.PredictionLockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api")
public class PredictionController {
 private final PredictionRepository predictions; private final UserRepository users; private final PredictionLockService lock;
 public PredictionController(PredictionRepository p,UserRepository u,PredictionLockService l){predictions=p;users=u;lock=l;}
 public record PredictionRequest(@NotBlank String matchId,@NotBlank @Size(max=40) String predictedOutcome){}
 @GetMapping("/predictions/{matchId}") public List<Prediction> list(@PathVariable String matchId){return predictions.findByMatchIdOrderByPointsDesc(matchId);}
 @PostMapping("/predictions") public ResponseEntity<?> create(@Valid @RequestBody PredictionRequest r,Authentication auth){
  if(auth==null)return ResponseEntity.status(401).build();
  if(lock.isLocked(r.matchId()))return ResponseEntity.status(409).body(Map.of("message","Predictions are locked because the match has started"));
  if(!Set.of("India", "Australia").contains(r.predictedOutcome()))return ResponseEntity.badRequest().body(Map.of("message","Choose India or Australia"));
  var u=users.findByEmail(auth.getName()).orElseThrow();
  if(predictions.existsByMatchIdAndUserId(r.matchId(),u.getId()))return ResponseEntity.status(409).body(Map.of("message","Prediction already submitted"));
  Prediction p=new Prediction();p.setMatchId(r.matchId());p.setUserId(u.getId());p.setPredictedOutcome(r.predictedOutcome());return ResponseEntity.status(201).body(predictions.save(p));
 }
 @GetMapping("/leaderboard/{matchId}") public List<Map<String,Object>> leaderboard(@PathVariable String matchId){
  return predictions.findByMatchIdOrderByPointsDesc(matchId).stream().map(p->{String name=users.findById(p.getUserId()).map(u->u.getName()).orElse("Fan");return Map.<String,Object>of("userName",name,"points",p.getPoints()==null?0:p.getPoints(),"prediction",p.getPredictedOutcome());}).toList();
 }
}
