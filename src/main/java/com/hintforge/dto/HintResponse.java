package com.hintforge.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI-generated hint response for a LeetCode problem")
public class HintResponse {

    @Schema(description = "Detected DSA topic/category", example = "Arrays + HashMap")
    private String topic;

    @Schema(description = "List of 3 progressive hints from beginner to optimization clue")
    private List<String> hints;

    @Schema(
        description = "Brute force approach direction without giving code",
        example = "Try checking every pair of elements with two nested loops."
    )
    private String bruteForceApproach;

    @Schema(
        description = "Clue toward the optimized solution approach",
        example = "Consider using a data structure that offers O(1) lookup time."
    )
    private String optimizedApproachClue;

    @Schema(description = "Expected time complexity of the optimal solution", example = "O(n)")
    private String expectedTimeComplexity;

    @Schema(description = "Important edge cases to consider when solving")
    private List<String> edgeCases;
}
