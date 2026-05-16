package com.hintforge.exception;

/**
 * OpenRouterApiException
 *
 * A custom Runtime Exception thrown when the OpenRouter API call fails.
 *
 * Why custom exceptions?
 * - Cleaner error handling (catch specific errors, not generic ones)
 * - Better error messages for debugging
 * - Keeps your service layer clean
 *
 * RuntimeException = unchecked exception (no need to declare throws)
 */
public class OpenRouterApiException extends RuntimeException {

    /**
     * Constructor with just a message
     * @param message - description of what went wrong
     */
    public OpenRouterApiException(String message) {
        super(message);
    }

    /**
     * Constructor with message + original cause (the underlying exception)
     * @param message - description of what went wrong
     * @param cause   - the original exception that caused this
     */
    public OpenRouterApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
