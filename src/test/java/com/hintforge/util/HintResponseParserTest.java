package com.hintforge.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hintforge.dto.HintResponse;
import com.hintforge.exception.HintParsingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for HintResponseParser.
 *
 * Tests verify that the parser correctly handles:
 * - Valid JSON responses from AI
 * - Markdown-wrapped JSON (```json ... ```)
 * - Missing or null fields (graceful fallback)
 * - Invalid JSON (exception thrown)
 * - Empty/null input (exception thrown)
 */
class HintResponseParserTest {

    private HintResponseParser parser;

    @BeforeEach
    void setUp() {
        // ObjectMapper is the Jackson JSON utility
        parser = new HintResponseParser(new ObjectMapper());
    }

    @Test
    @DisplayName("Should parse a valid JSON response correctly")
    void shouldParseValidJsonResponse() {
        // Arrange: a realistic AI response in JSON format
        String validJson = """
                {
                  "topic": "Arrays + HashMap",
                  "hints": [
                    "Think about storing previously seen values.",
                    "Can you find the complement in O(1)?",
                    "A HashMap allows O(1) average-time lookup."
                  ],
                  "bruteForceApproach": "Try checking every pair of elements with nested loops.",
                  "optimizedApproachClue": "Consider using a data structure that gives O(1) lookups.",
                  "expectedTimeComplexity": "O(n)",
                  "edgeCases": [
                    "Duplicate numbers in the array",
                    "Negative integers as targets",
                    "Array with only two elements"
                  ]
                }
                """;

        // Act
        HintResponse result = parser.parse(validJson);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTopic()).isEqualTo("Arrays + HashMap");
        assertThat(result.getHints()).hasSize(3);
        assertThat(result.getHints().get(0)).contains("previously seen values");
        assertThat(result.getExpectedTimeComplexity()).isEqualTo("O(n)");
        assertThat(result.getEdgeCases()).hasSize(3);
    }

    @Test
    @DisplayName("Should strip markdown code fences and parse correctly")
    void shouldStripMarkdownCodeFences() {
        // Arrange: AI sometimes wraps JSON in ```json ... ```
        String markdownWrappedJson = """
                ```json
                {
                  "topic": "Sliding Window",
                  "hints": ["Start with a fixed-size window.", "Try expanding and contracting.", "Track max/min as you slide."],
                  "bruteForceApproach": "Check all subarrays.",
                  "optimizedApproachClue": "Use two pointers to maintain a window.",
                  "expectedTimeComplexity": "O(n)",
                  "edgeCases": ["Empty array", "All same elements"]
                }
                ```
                """;

        // Act
        HintResponse result = parser.parse(markdownWrappedJson);

        // Assert
        assertThat(result.getTopic()).isEqualTo("Sliding Window");
        assertThat(result.getHints()).hasSize(3);
    }

    @Test
    @DisplayName("Should use defaults for missing optional fields")
    void shouldUseDefaultsForMissingFields() {
        // Arrange: minimal JSON with only required fields
        String minimalJson = """
                {
                  "topic": "Dynamic Programming",
                  "hints": ["Break into subproblems."],
                  "edgeCases": []
                }
                """;

        // Act
        HintResponse result = parser.parse(minimalJson);

        // Assert: defaults are used for missing fields
        assertThat(result.getTopic()).isEqualTo("Dynamic Programming");
        assertThat(result.getBruteForceApproach()).isEqualTo("Think about the naive approach first.");
        assertThat(result.getOptimizedApproachClue()).isEqualTo("Consider a more efficient data structure.");
        assertThat(result.getExpectedTimeComplexity()).isEqualTo("Not specified");
    }

    @Test
    @DisplayName("Should throw HintParsingException for invalid JSON")
    void shouldThrowExceptionForInvalidJson() {
        // Arrange: clearly invalid JSON
        String invalidJson = "This is not JSON at all!";

        // Act & Assert: expect an exception
        assertThatThrownBy(() -> parser.parse(invalidJson))
                .isInstanceOf(HintParsingException.class)
                .hasMessageContaining("not valid JSON");
    }

    @Test
    @DisplayName("Should throw HintParsingException for null input")
    void shouldThrowExceptionForNullInput() {
        assertThatThrownBy(() -> parser.parse(null))
                .isInstanceOf(HintParsingException.class)
                .hasMessageContaining("empty response");
    }

    @Test
    @DisplayName("Should throw HintParsingException for blank input")
    void shouldThrowExceptionForBlankInput() {
        assertThatThrownBy(() -> parser.parse("   "))
                .isInstanceOf(HintParsingException.class)
                .hasMessageContaining("empty response");
    }
}
