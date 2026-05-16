package com.hintforge.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body for generating LeetCode hints")
public class HintRequest {

    @NotBlank(message = "Problem title must not be blank")
    @Schema(
        description = "Title of the LeetCode problem",
        example = "Two Sum",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String title;

    @NotBlank(message = "Difficulty must not be blank")
    @Pattern(
        regexp = "^(Easy|Medium|Hard)$",
        message = "Difficulty must be one of: Easy, Medium, Hard"
    )
    @Schema(
        description = "Difficulty level of the problem",
        example = "Easy",
        allowableValues = {"Easy", "Medium", "Hard"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String difficulty;

    @NotBlank(message = "Problem statement must not be blank")
    @Schema(
        description = "The full problem statement text from LeetCode",
        example = "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String problemStatement;
}
