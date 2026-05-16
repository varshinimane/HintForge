package com.hintforge.controller;

import com.hintforge.dto.ErrorResponse;
import com.hintforge.dto.HintRequest;
import com.hintforge.dto.HintResponse;
import com.hintforge.service.HintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/hints")
@RequiredArgsConstructor
@Tag(
    name = "Hint Generator",
    description = "AI-powered endpoints for generating LeetCode hints without revealing solutions"
)
public class HintController {

    private final HintService hintService;

    @Operation(
        summary = "Generate hints for a LeetCode problem",
        description = "Sends the problem details to an AI model and returns progressive hints, topic detection, brute force direction, optimized approach clues, edge cases, and expected time complexity. NEVER returns full code solutions."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Hints generated successfully",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = HintResponse.class),
                examples = @ExampleObject(
                    name = "Two Sum Example",
                    value = "{\n  \"topic\": \"Arrays + HashMap\",\n  \"hints\": [\n    \"Think about storing previously seen numbers as you iterate.\",\n    \"For each number, can you find its complement in O(1) time?\",\n    \"A HashMap allows O(1) average-time lookup.\"\n  ],\n  \"bruteForceApproach\": \"Try checking every pair with two nested loops.\",\n  \"optimizedApproachClue\": \"Think about a data structure for O(1) lookups.\",\n  \"expectedTimeComplexity\": \"O(n)\",\n  \"edgeCases\": [\"Duplicate numbers\", \"Negative integers\", \"Target is zero\"]\n}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation failed — check your request fields",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "502",
            description = "AI service (OpenRouter) returned an error",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Unexpected internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping(
        value = "/generate",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<HintResponse> generateHints(@Valid @RequestBody HintRequest request) {
        log.info("Received hint generation request for: '{}' [{}]",
                request.getTitle(), request.getDifficulty());
        HintResponse response = hintService.generateHints(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
        summary = "Health check",
        description = "Verifies the HintForge API is running. No authentication required."
    )
    @ApiResponse(responseCode = "200", description = "API is up and running")
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("HintForge API is running!");
    }
}
