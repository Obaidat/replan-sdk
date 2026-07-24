package com.replan.ai.exception;

import com.replan.ai.client.AIClient;

import java.io.Serial;

/**
 * Raised for every failure encountered while talking to the AI service.
 *
 * <p>Unchecked by design: a caller that cannot do anything useful about an AI outage should not be
 * forced to declare it. {@link AIClient} guarantees this is the only exception
 * type it throws, so callers need exactly one catch block.
 *
 * <p>{@link #getStatusCode()} and {@link #getResponseBody()} are populated only for HTTP error
 * responses (4xx/5xx) and are {@code null} for transport-level failures such as a refused
 * connection, a timeout, or an unparseable payload.
 */
public class AIException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** HTTP status returned by the AI service, or {@code null} if no response was received. */
    private final Integer statusCode;

    /** Raw error body returned by the AI service, or {@code null} if no response was received. */
    private final String responseBody;

    /**
     * @param message description of what went wrong
     */
    public AIException(String message) {
        this(message, null, null, null);
    }

    /**
     * @param message description of what went wrong
     * @param cause   underlying failure
     */
    public AIException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    /**
     * @param message      description of what went wrong
     * @param statusCode   HTTP status returned by the AI service
     * @param responseBody raw error body returned by the AI service
     */
    public AIException(String message, Integer statusCode, String responseBody) {
        this(message, statusCode, responseBody, null);
    }

    /**
     * @param message      description of what went wrong
     * @param statusCode   HTTP status returned by the AI service, may be {@code null}
     * @param responseBody raw error body returned by the AI service, may be {@code null}
     * @param cause        underlying failure, may be {@code null}
     */
    public AIException(String message, Integer statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * @return the HTTP status returned by the AI service, or {@code null} for transport failures
     */
    public Integer getStatusCode() {
        return statusCode;
    }

    /**
     * @return the raw error body returned by the AI service, or {@code null} for transport failures
     */
    public String getResponseBody() {
        return responseBody;
    }
}
