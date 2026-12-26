package com.krikbuzz.service;

import com.krikbuzz.model.Ball;
import com.krikbuzz.repo.BallRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.*;

@Service
public class AiService {

    private final BallRepository balls;

    @Value("${app.ai.provider:local}")
    private String provider;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:llama-3.3-70b-versatile}")
    private String model;

    public AiService(BallRepository balls) {
        this.balls = balls;
    }

    public Map<String, String> ask(String matchId, String question) {

        List<Ball> feed =
                balls.findTop30ByMatchIdOrderBySeqDesc(matchId);

        Collections.reverse(feed);

        int runs = feed.stream()
                .mapToInt(Ball::getRuns)
                .sum();

        long wickets = feed.stream()
                .filter(Ball::isWicket)
                .count();

        String context = feed.stream()
                .map(b -> "Ball " + b.getOverNumber() + "."
                        + b.getBallNumber() + ": "
                        + b.getRuns() + " run(s), wicket="
                        + b.isWicket() + ". " + b.getCommentary())
                .reduce("", (a, b) -> a + "\n" + b);

        String aiAnswer = callGroq(
                "Answer only from this stored cricket feed. "
                + "If the answer is not present, say the feed does not contain it. "
                + "Never invent players, teams, or events.",
                "Stored match feed:\n" + context
                        + "\nQuestion: " + question
        );

        if (aiAnswer != null && !aiAnswer.isBlank()) {
            return Map.of(
                    "answer", aiAnswer,
                    "source", "stored match ball records",
                    "mode", "groq"
            );
        }

        String q = question == null
                ? ""
                : question.toLowerCase(Locale.ROOT);

        String answer;

        if (feed.isEmpty()) {
            answer = "No ball events have been recorded yet. "
                    + "The demo feed will begin shortly.";
        } else if (q.contains("wicket")) {
            answer = "The latest 30 recorded deliveries contain "
                    + wickets + " wicket(s).";
        } else {
            answer = "The latest 30 recorded deliveries contain "
                    + runs + " run(s) and " + wickets
                    + " wicket(s). Ask about runs, wickets, "
                    + "or the latest delivery.";
        }

        return Map.of(
                "answer", answer,
                "source", "stored match ball records",
                "mode", "local-fallback"
        );
    }

    public String commentary(Ball ball, String fallback) {

        String prompt =
                "Write one concise, family-friendly cricket commentary "
                + "sentence for this exact delivery. "
                + "Do not invent player names or extra match facts. "
                + "Over " + ball.getOverNumber()
                + "." + ball.getBallNumber()
                + ", runs=" + ball.getRuns()
                + ", wicket=" + ball.isWicket()
                + ". Base event: " + fallback;

        String generated = callGroq(
                "You are a cricket radio commentator. "
                + "Use only the supplied delivery facts.",
                prompt
        );

        return generated == null || generated.isBlank()
                ? fallback
                : generated;
    }

    public boolean moderate(String message) {

        String answer = callGroq(
                "You are a conservative chat safety classifier. "
                + "Return exactly ALLOW or BLOCK. "
                + "Block threats, targeted harassment, hate, "
                + "sexual exploitation, and explicit slurs. "
                + "Otherwise ALLOW.",
                message
        );

        if (answer != null) {
            return answer.trim()
                    .toUpperCase(Locale.ROOT)
                    .startsWith("BLOCK");
        }

        String lower = message.toLowerCase(Locale.ROOT);

        return lower.matches(
                ".*\\b(kill you|go die|racial slur)\\b.*"
        );
    }

    private String callGroq(String system, String user) {

        boolean keyLoaded = apiKey != null && !apiKey.isBlank();

        System.out.println("========== GROQ AI DEBUG ==========");
        System.out.println("AI PROVIDER: " + provider);
        System.out.println("AI MODEL: " + model);
        System.out.println("AI API KEY LOADED: " + keyLoaded);

        if (!"groq".equalsIgnoreCase(provider)
                || !keyLoaded) {

            System.out.println("GROQ STATUS: Provider or API key missing");
            System.out.println("===================================");
            return null;
        }

        try {

            Map response = RestClient.create(
                    "https://api.groq.com/openai/v1"
            )
            .post()
            .uri("/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .body(Map.of(
                    "model", model,
                    "temperature", 0.2,
                    "messages", List.of(
                            Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", user)
                    )
            ))
            .retrieve()
            .body(Map.class);

            if (response == null) {
                System.out.println("GROQ ERROR: Empty response");
                return null;
            }

            List choices = (List) response.get("choices");

            if (choices == null || choices.isEmpty()) {
                System.out.println("GROQ ERROR: No choices returned");
                return null;
            }

            Map choice = (Map) choices.get(0);
            Map message = (Map) choice.get("message");

            Object content = message == null
                    ? null
                    : message.get("content");

            if (content == null) {
                System.out.println("GROQ ERROR: Empty AI content");
                return null;
            }

            System.out.println("GROQ STATUS: SUCCESS");
            System.out.println("===================================");

            return content.toString().trim();

        } catch (RestClientResponseException e) {

            System.err.println("GROQ HTTP ERROR: "
                    + e.getStatusCode());

            System.err.println("GROQ ERROR DETAILS: "
                    + e.getResponseBodyAsString());

            return null;

        } catch (Exception e) {

            System.err.println("GROQ CONNECTION ERROR: "
                    + e.getClass().getSimpleName()
                    + " - " + e.getMessage());

            return null;
        }
    }
}
