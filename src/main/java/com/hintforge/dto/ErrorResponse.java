package com.hintforge.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard error response returned on API failures")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Short error label", example = "Validation Failed")
    private String error;

    @Schema(description = "Human-readable error message", example = "Difficulty must be one of: Easy, Medium, Hard")
    private String message;

    @Schema(description = "The API path where the error occurred", example = "/api/hints/generate")
    private String path;

    @Schema(description = "Timestamp when the error occurred")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
