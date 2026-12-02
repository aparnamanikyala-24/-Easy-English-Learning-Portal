package com.fluentfriend.controller;

import com.fluentfriend.model.ChatModels.*;
import com.fluentfriend.service.GrammarCoachService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final GrammarCoachService coachService;

    public ApiController(GrammarCoachService coachService) {
        this.coachService = coachService;
    }

    @PostMapping("/auth/signup")
    public AuthResponse signup(@RequestBody AuthRequest request) {
        return coachService.signup(request);
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return coachService.login(request);
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return coachService.analyzeAndReply(request.message(), request.turnCount());
    }

    @GetMapping("/jams")
    public List<JamTopic> jams() {
        return coachService.getJams();
    }

    @GetMapping("/gd/topics")
    public List<GdTopic> gdTopics() {
        return coachService.getGdTopics();
    }

    @PostMapping("/gd/reply")
    public GdResponse gdReply(@RequestBody GdRequest request) {
        return coachService.respondInGd(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "FluentFriend Java Backend");
    }
}
