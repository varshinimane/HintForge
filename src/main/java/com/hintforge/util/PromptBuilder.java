package com.hintforge.util;

import com.hintforge.dto.HintRequest;
import org.springframework.stereotype.Component;

/**
 * PromptBuilder - Utility class for building AI prompts.
 *
 * This is one of the most important classes in the project.
 * The quality of hints depends entirely on the prompt we send to the AI.
 *
 * @Component = Spring manages this as a bean (can be autowired)
 */
@Component
public class PromptBuilder {

    /**
     * Builds the SYSTEM prompt — sets the AI's behavior rules.
     *
     * The system prompt is like a job description for the AI.
     * It tells the AI what role to play and what rules to follow.
     *
     * IMPORTANT AI RULES enforced here:
     * - Never give complete code solutions
     * - Only provide progressive hints
     * - Encourage thinking, not copying
     */
    public String buildSystemPrompt() {
        return """
                You are HintForge, an expert coding mentor and DSA (Data Structures & Algorithms) coach.
                
                Your ONLY job is to help users think through LeetCode problems — NOT to solve them.
                
                STRICT RULES you must ALWAYS follow:
                1. NEVER provide complete code solutions in any programming language.
                2. NEVER directly solve the problem or give a step-by-step algorithm that acts as a solution.
                3. ONLY give conceptual hints, clues, and thought-provoking questions.
                4. Encourage the user to think — use phrases like "Have you considered...", "What if you tried...", "Think about..."
                5. Keep hints progressive: beginner → intermediate → optimization.
                6. Always detect the DSA topic/category the problem belongs to.
                7. Always identify important edge cases without solving them.
                8. Always suggest the expected time complexity without revealing HOW to achieve it.
                
                Your response MUST be valid JSON in EXACTLY this format:
                {
                  "topic": "<DSA topic, e.g., Arrays + HashMap>",
                  "hints": [
                    "<Hint 1: beginner clue — very gentle nudge>",
                    "<Hint 2: stronger clue — points toward the right approach>",
                    "<Hint 3: optimization clue — hints at the optimal solution>"
                  ],
                  "bruteForceApproach": "<Describe the brute force direction without giving code>",
                  "optimizedApproachClue": "<A clue about the optimized approach without revealing it>",
                  "expectedTimeComplexity": "<e.g., O(n), O(n log n)>",
                  "edgeCases": [
                    "<edge case 1>",
                    "<edge case 2>",
                    "<edge case 3>"
                  ]
                }
                
                Return ONLY the JSON object. No extra text, no markdown, no explanation outside the JSON.
                """;
    }

    /**
     * Builds the USER prompt — the actual problem input.
     *
     * This combines the problem details into a structured message
     * that the AI will use to generate targeted hints.
     *
     * @param request - the HintRequest with title, difficulty, and problem statement
     * @return formatted prompt string
     */
    public String buildUserPrompt(HintRequest request) {
        return String.format("""
                Please generate hints for the following LeetCode problem:
                
                Problem Title: %s
                Difficulty: %s
                
                Problem Statement:
                %s
                
                Remember:
                - DO NOT give code or a complete solution.
                - Give ONLY progressive hints to help me think through the problem.
                - Detect the DSA topic and identify edge cases.
                - Respond in the required JSON format only.
                """,
                request.getTitle(),
                request.getDifficulty(),
                request.getProblemStatement()
        );
    }
}
