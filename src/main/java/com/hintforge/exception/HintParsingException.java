package com.hintforge.exception;

/**
 * HintParsingException
 *
 * Thrown when the AI response from OpenRouter cannot be parsed
 * into a valid HintResponse object.
 *
 * Example: AI returns malformed JSON or unexpected text format.
 */
public class HintParsingException extends RuntimeException {

    public HintParsingException(String message) {
        super(message);
    }

    public HintParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
