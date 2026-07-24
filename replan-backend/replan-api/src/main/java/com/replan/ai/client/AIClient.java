package com.replan.ai.client;

import com.replan.ai.dto.request.AIRequest;
import com.replan.ai.dto.response.AIResponse;
import com.replan.ai.exception.AIException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.UnknownContentTypeException;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;

@Component
public class AIClient {

    private static final String PROCESS_CASE_PATH = "/cases/process";
    private static final int MAX_ERROR_BODY_CHARS = 2_000;
    private final RestClient restClient;

    public AIClient(@Qualifier("aiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public AIResponse processCase(AIRequest request) {
        if (request == null) {
            throw new AIException("AIRequest must not be null");
        }

        try {
            AIResponse response = restClient.post()
                    .uri(PROCESS_CASE_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, this::handleClientError)
                    .onStatus(HttpStatusCode::is5xxServerError, this::handleServerError)
                    .body(AIResponse.class);

            if (response == null) {
                throw new AIException(
                        "AI service returned an empty body from POST " + PROCESS_CASE_PATH);
            }
            return response;

        } catch (AIException ex) {
            throw ex;

        } catch (ResourceAccessException ex) {
            throw new AIException(describeTransportFailure(ex), ex);

        } catch (UnknownContentTypeException ex) {
            throw new AIException(
                    "AI service replied with unsupported content type " + ex.getContentType()
                            + "; expected " + MediaType.APPLICATION_JSON_VALUE,
                    ex.getStatusCode().value(),
                    truncate(ex.getResponseBodyAsString()),
                    ex);

        } catch (RestClientException ex) {
            if (ex.getCause() instanceof AIException aiCause) {
                throw aiCause;
            }
            throw new AIException(
                    "Failed to read the AI service response from POST " + PROCESS_CASE_PATH
                            + "; the payload did not match the expected schema", ex);

        } catch (HttpMessageConversionException ex) {
            throw new AIException("Failed to serialise AIRequest for the AI service", ex);

        } catch (RuntimeException ex) {
            throw new AIException(
                    "Unexpected failure calling the AI service at POST " + PROCESS_CASE_PATH, ex);
        }
    }

    private void handleClientError(org.springframework.http.HttpRequest request,
                                   ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        String body = readBody(response);
        throw new AIException(
                "AI service rejected the request with HTTP " + status
                        + " on POST " + PROCESS_CASE_PATH,
                status,
                body);
    }

    private void handleServerError(org.springframework.http.HttpRequest request,
                                   ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        String body = readBody(response);
        throw new AIException(
                "AI service failed with HTTP " + status + " on POST " + PROCESS_CASE_PATH,
                status,
                body);
    }

    private static String readBody(ClientHttpResponse response) {
        try (InputStream body = response.getBody()) {
            return truncate(new String(body.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException ex) {
            return "<error body unavailable: " + ex.getMessage() + ">";
        }
    }

    private static String describeTransportFailure(ResourceAccessException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpConnectTimeoutException) {
                return "Timed out connecting to the AI service; check ai.connect-timeout";
            }
            if (cause instanceof ConnectException) {
                return "Connection to the AI service was refused; is it running and is "
                        + "ai.base-url correct?";
            }
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) {
                return "Timed out waiting for the AI service to respond to POST "
                        + PROCESS_CASE_PATH + "; check ai.read-timeout";
            }
        }
        return "Could not reach the AI service at POST " + PROCESS_CASE_PATH;
    }

    private static String truncate(String value) {
        if (value == null || value.length() <= MAX_ERROR_BODY_CHARS) {
            return value;
        }
        return value.substring(0, MAX_ERROR_BODY_CHARS) + "... (truncated)";
    }
}
