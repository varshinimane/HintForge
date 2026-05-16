package com.hintforge.client;

import com.hintforge.dto.OpenRouterRequest;
import com.hintforge.dto.OpenRouterResponse;
import com.hintforge.exception.OpenRouterApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * OpenRouterClient - Handles all HTTP communication with the OpenRouter API.
 *
 * This class is responsible for:
 * 1. Building the HTTP request with proper headers
 * 2. Sending the request to OpenRouter
 * 3. Returning the raw response
 * 4. Handling HTTP-level errors cleanly
 *
 * @Component = Spring manages this as a bean
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OpenRouterClient {

    // Injected by Spring from application.properties
    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.base-url}")
    private String baseUrl;

    @Value("${openrouter.api.model}")
    private String model;

    // Spring HTTP client — configured in AppConfig with timeouts
    private final RestTemplate restTemplate;

    /**
     * Sends a chat completion request to OpenRouter and returns the raw response.
     *
     * @param systemPrompt - instructions for the AI (how to behave)
     * @param userPrompt   - the actual user message (the problem details)
     * @return OpenRouterResponse - the raw API response
     * @throws OpenRouterApiException - if the API call fails
     */
    public OpenRouterResponse sendChatRequest(String systemPrompt, String userPrompt) {
        // Step 1: Build request headers
        HttpHeaders headers = buildHeaders();

        // Step 2: Build request body
        OpenRouterRequest requestBody = buildRequestBody(systemPrompt, userPrompt);

        // Step 3: Combine headers + body into an HttpEntity
        HttpEntity<OpenRouterRequest> httpEntity = new HttpEntity<>(requestBody, headers);

        log.info("Sending request to OpenRouter API with model: {}", model);
        log.debug("User prompt length: {} characters", userPrompt.length());

        // Step 4: Make the API call and handle errors
        try {
            ResponseEntity<OpenRouterResponse> response = restTemplate.exchange(
                    baseUrl,                      // URL
                    HttpMethod.POST,              // HTTP Method
                    httpEntity,                   // Request (headers + body)
                    OpenRouterResponse.class      // What to map the response to
            );

            log.info("OpenRouter API responded with status: {}", response.getStatusCode());
            return response.getBody();

        } catch (HttpClientErrorException e) {
            // 4xx errors: Bad request, Unauthorized, etc.
            log.error("OpenRouter client error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());

            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new OpenRouterApiException("Invalid OpenRouter API key. Check your OPENROUTER_API_KEY environment variable.");
            } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new OpenRouterApiException("OpenRouter API rate limit exceeded. Please try again later.");
            } else {
                throw new OpenRouterApiException("OpenRouter API request failed: " + e.getMessage(), e);
            }

        } catch (HttpServerErrorException e) {
            // 5xx errors: OpenRouter server issues
            log.error("OpenRouter server error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new OpenRouterApiException("OpenRouter server error: " + e.getStatusCode(), e);

        } catch (ResourceAccessException e) {
            // Network errors: timeout, connection refused, etc.
            log.error("Network error calling OpenRouter: {}", e.getMessage());
            throw new OpenRouterApiException("Network error: Could not connect to OpenRouter API. Check your internet connection.", e);
        }
    }

    /**
     * Builds the required HTTP headers for OpenRouter API.
     *
     * OpenRouter requires:
     * - Authorization: Bearer <your-api-key>
     * - Content-Type: application/json
     */
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(apiKey); // Sets: Authorization: Bearer <apiKey>

        // Optional: Identify your app to OpenRouter (good practice)
        headers.set("HTTP-Referer", "https://github.com/hintforge");
        headers.set("X-Title", "HintForge - LeetCode Hint Generator");

        return headers;
    }

    /**
     * Builds the OpenRouter request body with model, messages, and parameters.
     */
    private OpenRouterRequest buildRequestBody(String systemPrompt, String userPrompt) {
        // Build the message list: [system message, user message]
        List<OpenRouterRequest.Message> messages = List.of(
                OpenRouterRequest.Message.builder()
                        .role("system")
                        .content(systemPrompt)
                        .build(),
                OpenRouterRequest.Message.builder()
                        .role("user")
                        .content(userPrompt)
                        .build()
        );

        return OpenRouterRequest.builder()
                .model(model)
                .messages(messages)
                .maxTokens(1000)       // Enough for detailed hints
                .temperature(0.7)      // Slightly creative but mostly consistent
                .build();
    }
}
