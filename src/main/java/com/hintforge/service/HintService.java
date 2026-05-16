package com.hintforge.service;

import com.hintforge.client.OpenRouterClient;
import com.hintforge.dto.HintRequest;
import com.hintforge.dto.HintResponse;
import com.hintforge.dto.OpenRouterResponse;
import com.hintforge.exception.HintParsingException;
import com.hintforge.exception.OpenRouterApiException;
import com.hintforge.util.HintResponseParser;
import com.hintforge.util.PromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * HintService - Core business logic layer.
 *
 * This service orchestrates the full flow:
 * 1. Build the AI prompt
 * 2. Call OpenRouter via the client
 * 3. Parse the AI response
 * 4. Return structured hints
 *
 * @Service = Spring manages this as a service bean
 *
 * Layer responsibilities:
 * Controller → receives HTTP request, delegates to Service
 * Service    → business logic, orchestrates Client + Utils
 * Client     → handles HTTP calls to external APIs
 * Utils      → helpers (prompt building, response parsing)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HintService {

    private final OpenRouterClient openRouterClient;   // Makes API calls
    private final PromptBuilder promptBuilder;          // Builds AI prompts
    private final HintResponseParser hintResponseParser; // Parses AI responses

    /**
     * Main method: Generates hints for a given LeetCode problem.
     *
     * @param request - the user's problem details (title, difficulty, statement)
     * @return HintResponse - structured hints with topic, edge cases, and complexity
     */
    public HintResponse generateHints(HintRequest request) {
        log.info("Generating hints for problem: '{}' [{}]", request.getTitle(), request.getDifficulty());

        // Step 1: Build the system and user prompts
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(request);

        // Step 2: Call OpenRouter API
        OpenRouterResponse aiResponse;
        try {
            aiResponse = openRouterClient.sendChatRequest(systemPrompt, userPrompt);
        } catch (OpenRouterApiException e) {
            // Re-throw as-is (already a known exception type)
            throw e;
        } catch (Exception e) {
            // Wrap any unexpected exception
            throw new OpenRouterApiException("Unexpected error while calling AI service: " + e.getMessage(), e);
        }

        // Step 3: Validate that we got a non-empty response
        if (aiResponse == null) {
            throw new OpenRouterApiException("AI service returned null response");
        }

        String rawContent = aiResponse.getFirstChoiceContent();
        if (rawContent == null || rawContent.isBlank()) {
            throw new HintParsingException("AI service returned empty content in response");
        }

        log.debug("Raw AI response content received (length: {} chars)", rawContent.length());

        // Step 4: Parse the AI response into our HintResponse DTO
        HintResponse hintResponse = hintResponseParser.parse(rawContent);

        log.info("Successfully generated hints for problem: '{}' | Topic: {}",
                request.getTitle(), hintResponse.getTopic());

        return hintResponse;
    }
}
