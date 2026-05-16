package com.hintforge.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hintforge.dto.HintResponse;
import com.hintforge.exception.HintParsingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * HintResponseParser - Parses the raw AI text response into a HintResponse object.
 *
 * The AI returns a JSON string inside its message.
 * This class extracts and converts that JSON into our HintResponse DTO.
 *
 * Why is this a separate class?
 * - Single Responsibility Principle: each class does ONE job.
 * - Easier to test and modify independently.
 * - Keeps the service layer clean.
 */
@Slf4j
@Component
@RequiredArgsConstructor // Lombok: generates constructor for final fields (used for DI)
public class HintResponseParser {

    // ObjectMapper is Jackson's main class for JSON parsing
    private final ObjectMapper objectMapper;

    /**
     * Parses the raw AI response text into a structured HintResponse.
     *
     * @param rawContent - the raw text content from the AI response
     * @return HintResponse - the parsed, structured hint data
     * @throws HintParsingException - if parsing fails
     */
    public HintResponse parse(String rawContent) {
        if (rawContent == null || rawContent.isBlank()) {
            throw new HintParsingException("AI returned an empty response");
        }

        // Step 1: Clean the response
        // Sometimes AI wraps JSON in markdown code blocks like ```json ... ```
        String cleanedJson = extractJson(rawContent);
        log.debug("Cleaned JSON from AI response: {}", cleanedJson);

        // Step 2: Parse the JSON string into a JsonNode tree
        JsonNode root;
        try {
            root = objectMapper.readTree(cleanedJson);
        } catch (Exception e) {
            log.error("Failed to parse AI response as JSON: {}", cleanedJson);
            throw new HintParsingException("AI response is not valid JSON: " + e.getMessage(), e);
        }

        // Step 3: Extract each field from the JSON tree
        try {
            String topic = getTextOrDefault(root, "topic", "Unknown Topic");
            List<String> hints = getStringList(root, "hints");
            String bruteForce = getTextOrDefault(root, "bruteForceApproach", "Think about the naive approach first.");
            String optimizedClue = getTextOrDefault(root, "optimizedApproachClue", "Consider a more efficient data structure.");
            String timeComplexity = getTextOrDefault(root, "expectedTimeComplexity", "Not specified");
            List<String> edgeCases = getStringList(root, "edgeCases");

            return HintResponse.builder()
                    .topic(topic)
                    .hints(hints)
                    .bruteForceApproach(bruteForce)
                    .optimizedApproachClue(optimizedClue)
                    .expectedTimeComplexity(timeComplexity)
                    .edgeCases(edgeCases)
                    .build();

        } catch (Exception e) {
            throw new HintParsingException("Failed to extract fields from AI JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Strips markdown code fences if the AI wrapped JSON in them.
     * E.g., removes ```json ... ``` or ``` ... ```
     */
    private String extractJson(String content) {
        String trimmed = content.trim();

        // Remove markdown code block markers
        if (trimmed.startsWith("```")) {
            // Remove first line (```json or ```)
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            // Remove trailing ```
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.lastIndexOf("```"));
            }
        }

        return trimmed.trim();
    }

    /**
     * Safely gets a text value from a JSON node.
     * Returns defaultValue if the field is missing or null.
     */
    private String getTextOrDefault(JsonNode root, String fieldName, String defaultValue) {
        JsonNode node = root.get(fieldName);
        if (node != null && !node.isNull()) {
            return node.asText();
        }
        return defaultValue;
    }

    /**
     * Safely extracts a JSON array field as a List of Strings.
     * Returns an empty list if the field is missing.
     */
    private List<String> getStringList(JsonNode root, String fieldName) {
        List<String> result = new ArrayList<>();
        JsonNode arrayNode = root.get(fieldName);

        if (arrayNode != null && arrayNode.isArray()) {
            for (JsonNode item : arrayNode) {
                if (item != null && !item.isNull()) {
                    result.add(item.asText());
                }
            }
        }

        return result;
    }
}
