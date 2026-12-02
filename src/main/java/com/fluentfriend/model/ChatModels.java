package com.fluentfriend.model;

import java.util.List;

public class ChatModels {

    public record AuthRequest(String name, String email, String password) {}

    public record AuthResponse(boolean success, String message, String name, String email) {}

    public record ChatRequest(String message, int turnCount) {}

    public record ChatResponse(
            String original,
            String corrected,
            boolean hasFix,
            List<String> tips,
            String buddyReply,
            boolean suggestJam
    ) {}

    public record JamTopic(
            String id,
            String title,
            String level,
            String prompt,
            List<String> ideas
    ) {}

    public record GdRequest(String topicId, String message, int round) {}

    public record GdMessage(String speaker, String role, String text) {}

    public record GdResponse(
            String original,
            String corrected,
            boolean hasFix,
            List<String> tips,
            List<GdMessage> responses
    ) {}

    public record GdTopic(
            String id,
            String title,
            String desc,
            List<GdMessage> openingMessages,
            List<String> starterHints
    ) {}
}
