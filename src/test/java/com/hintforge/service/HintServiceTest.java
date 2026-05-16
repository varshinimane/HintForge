package com.hintforge.service;

import com.hintforge.client.OpenRouterClient;
import com.hintforge.dto.HintRequest;
import com.hintforge.dto.HintResponse;
import com.hintforge.dto.OpenRouterResponse;
import com.hintforge.exception.OpenRouterApiException;
import com.hintforge.util.HintResponseParser;
import com.hintforge.util.PromptBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for HintService.
 *
 * We use Mockito to mock dependencies (OpenRouterClient, PromptBuilder, HintResponseParser)
 * so we test ONLY the HintService logic in isolation.
 *
 * @ExtendWith(MockitoExtension.class) — activates Mockito annotations
 * @Mock — creates a mock (fake) version of the class
 * @InjectMocks — creates the real HintService and injects mocks into it
 */
@ExtendWith(MockitoExtension.class)
class HintServiceTest {

    @Mock
    private OpenRouterClient openRouterClient;

    @Mock
    private PromptBuilder promptBuilder;

    @Mock
    private HintResponseParser hintResponseParser;

    @InjectMocks
    private HintService hintService;

    private HintRequest sampleRequest;
    private HintResponse sampleResponse;

    @BeforeEach
    void setUp() {
        // Create a sample request
        sampleRequest = HintRequest.builder()
                .title("Two Sum")
                .difficulty("Easy")
                .problemStatement("Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.")
                .build();

        // Create a sample expected response
        sampleResponse = HintResponse.builder()
                .topic("Arrays + HashMap")
                .hints(List.of(
                        "Think about storing previously seen numbers.",
                        "Can you reduce nested loops using faster lookup?",
                        "A HashMap may help achieve O(n) time."
                ))
                .bruteForceApproach("Try every pair of elements with two nested loops.")
                .optimizedApproachClue("Consider a data structure that offers O(1) lookup.")
                .expectedTimeComplexity("O(n)")
                .edgeCases(List.of("Duplicate numbers", "Negative integers"))
                .build();
    }

    @Test
    @DisplayName("Should successfully generate hints for a valid request")
    void shouldGenerateHintsSuccessfully() {
        // Arrange: Set up mock behaviors
        when(promptBuilder.buildSystemPrompt()).thenReturn("system prompt");
        when(promptBuilder.buildUserPrompt(sampleRequest)).thenReturn("user prompt");

        // Create a mock OpenRouter response
        OpenRouterResponse mockApiResponse = createMockOpenRouterResponse("{ \"topic\": \"Arrays + HashMap\" }");
        when(openRouterClient.sendChatRequest(anyString(), anyString())).thenReturn(mockApiResponse);

        when(hintResponseParser.parse(anyString())).thenReturn(sampleResponse);

        // Act
        HintResponse result = hintService.generateHints(sampleRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTopic()).isEqualTo("Arrays + HashMap");
        assertThat(result.getHints()).hasSize(3);
        assertThat(result.getExpectedTimeComplexity()).isEqualTo("O(n)");

        // Verify interactions
        verify(promptBuilder, times(1)).buildSystemPrompt();
        verify(promptBuilder, times(1)).buildUserPrompt(sampleRequest);
        verify(openRouterClient, times(1)).sendChatRequest(anyString(), anyString());
        verify(hintResponseParser, times(1)).parse(anyString());
    }

    @Test
    @DisplayName("Should throw OpenRouterApiException when AI client fails")
    void shouldThrowExceptionWhenClientFails() {
        // Arrange
        when(promptBuilder.buildSystemPrompt()).thenReturn("system prompt");
        when(promptBuilder.buildUserPrompt(sampleRequest)).thenReturn("user prompt");
        when(openRouterClient.sendChatRequest(anyString(), anyString()))
                .thenThrow(new OpenRouterApiException("API connection failed"));

        // Act & Assert
        assertThatThrownBy(() -> hintService.generateHints(sampleRequest))
                .isInstanceOf(OpenRouterApiException.class)
                .hasMessageContaining("API connection failed");
    }

    @Test
    @DisplayName("Should throw exception when AI returns null response")
    void shouldThrowExceptionWhenAiReturnsNull() {
        // Arrange
        when(promptBuilder.buildSystemPrompt()).thenReturn("system prompt");
        when(promptBuilder.buildUserPrompt(sampleRequest)).thenReturn("user prompt");
        when(openRouterClient.sendChatRequest(anyString(), anyString())).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> hintService.generateHints(sampleRequest))
                .isInstanceOf(OpenRouterApiException.class)
                .hasMessageContaining("null response");
    }

    // ============================================================
    // Helper: Create a mock OpenRouterResponse
    // ============================================================
    private OpenRouterResponse createMockOpenRouterResponse(String content) {
        OpenRouterResponse.Message message = new OpenRouterResponse.Message();
        message.setRole("assistant");
        message.setContent(content);

        OpenRouterResponse.Choice choice = new OpenRouterResponse.Choice();
        choice.setMessage(message);
        choice.setFinishReason("stop");

        OpenRouterResponse response = new OpenRouterResponse();
        response.setChoices(List.of(choice));

        return response;
    }
}
