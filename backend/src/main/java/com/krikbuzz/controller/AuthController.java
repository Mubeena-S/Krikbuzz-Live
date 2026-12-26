package com.krikbuzz.controller;

import com.krikbuzz.model.AppUser;
import com.krikbuzz.repo.UserRepository;
import com.krikbuzz.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public record Signup(@NotBlank String name,@Email @NotBlank String email,@NotBlank @Size(min=8, max=72) String password){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 @PostMapping("/signup") public ResponseEntity<?> signup(@Valid @RequestBody Signup r){
  if(users.findByEmail(r.email()).isPresent())return ResponseEntity.status(409).body(Map.of("message","Email already registered"));
  AppUser u=new AppUser();u.setName(r.name());u.setEmail(r.email());u.setPassword(encoder.encode(r.password()));u.setRole("USER");users.save(u);
  return ResponseEntity.status(201).body(token(u));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody Login r){
  AppUser u=users.findByEmail(r.email()).orElse(null);
  if(u==null||!encoder.matches(r.password(),u.getPassword()))return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
  return ResponseEntity.ok(token(u));
 }
 private Map<String,Object> token(AppUser u){return Map.of("token",jwt.generate(u.getEmail(),u.getRole()),"name",u.getName(),"email",u.getEmail(),"role",u.getRole());}
}
