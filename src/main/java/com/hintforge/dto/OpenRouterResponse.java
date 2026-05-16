package com.hintforge.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OpenRouterResponse - Maps the JSON response from OpenRouter API.
 *
 * OpenRouter returns responses in OpenAI-compatible format.
 * We use @JsonIgnoreProperties(ignoreUnknown = true) to safely ignore
 * fields we don't need (like usage stats, model info, etc.)
 *
 * Example response structure:
 * {
 *   "choices": [
 *     {
 *       "message": {
 *         "role": "assistant",
 *         "content": "Here are your hints..."
 *       }
 *     }
 *   ]
 * }
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenRouterResponse {

    /**
     * List of response choices from the AI.
     * We always use choices[0] — the first (and usually only) response.
     */
    private List<Choice> choices;

    // ============================================================
    // Inner class: Represents one response choice from the AI
    // ============================================================
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {

        /**
         * The actual message from the AI assistant
         */
        private Message message;

        /**
         * Why the AI stopped (e.g., "stop" means it finished normally)
         */
        @JsonProperty("finish_reason")
        private String finishReason;
    }

    // ============================================================
    // Inner class: The message object inside each choice
    // ============================================================
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Message {

        /**
         * Role is "assistant" for AI responses
         */
        private String role;

        /**
         * The actual text content of the AI's response.
         * This is what we parse to extract hints, topics, etc.
         */
        private String content;
    }

    /**
     * Helper method to extract the text content from the first choice.
     * Returns null if no choices are available.
     */
    public String getFirstChoiceContent() {
        if (choices != null && !choices.isEmpty()
                && choices.get(0).getMessage() != null) {
            return choices.get(0).getMessage().getContent();
        }
        return null;
    }
}
