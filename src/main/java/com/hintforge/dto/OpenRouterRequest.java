package com.hintforge.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OpenRouterRequest - The request body structure for OpenRouter API calls.
 *
 * OpenRouter follows the OpenAI API format.
 * Reference: https://openrouter.ai/docs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenRouterRequest {

    /**
     * The model ID to use.
     * Example: "openai/gpt-3.5-turbo"
     */
    private String model;

    /**
     * List of messages in the conversation.
     * We always send: [system message, user message]
     */
    private List<Message> messages;

    /**
     * Maximum tokens in the AI response.
     * 1000 tokens ≈ ~750 words — enough for detailed hints.
     */
    @JsonProperty("max_tokens")
    private int maxTokens;

    /**
     * Temperature controls randomness (0.0 = deterministic, 1.0 = creative).
     * We use 0.7 for a balance of consistency and creativity.
     */
    private double temperature;

    // ============================================================
    // Inner class: Represents a single chat message
    // ============================================================
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message {

        /**
         * Role of the message sender.
         * "system" = instructions to the AI
         * "user"   = what the user sends
         */
        private String role;

        /**
         * The actual text content of the message.
         */
        private String content;
    }
}
