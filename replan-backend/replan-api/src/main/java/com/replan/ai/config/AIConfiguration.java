package com.replan.ai.config;

import com.replan.ai.client.AIClient;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

/**
 * Wiring for the AI integration module.
 *
 * <p>Exposes exactly one bean — {@code aiRestClient} — pre-configured with the base URL, JSON
 * content negotiation, and connect/read timeouts taken from {@link AIProperties}.
 *
 * <p><strong>Deliberately does not declare an {@link ObjectMapper} bean.</strong> Spring Boot's
 * {@code JacksonAutoConfiguration} backs off when it finds a user-supplied {@code ObjectMapper},
 * so publishing one here would silently replace the application-wide mapper. The mapper below is
 * built as a plain object and handed only to this client's message converter, keeping the module's
 * JSON behaviour isolated from the rest of the application in both directions.
 */
@Configuration
@EnableConfigurationProperties(AIProperties.class)
public class AIConfiguration {

    /**
     * Builds the {@link RestClient} used by
     * {@link AIClient} to reach the AI service.
     *
     * @param properties bound {@code ai.*} settings
     * @return a client bound to {@link AIProperties#baseUrl()} with JSON defaults and timeouts
     */
    @Bean
    public RestClient aiRestClient(AIProperties properties) {
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.DEFAULTS
                .withConnectTimeout(properties.connectTimeout())
                .withReadTimeout(properties.readTimeout());

        MappingJackson2HttpMessageConverter jsonConverter =
                new MappingJackson2HttpMessageConverter(aiObjectMapper());

        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(ClientHttpRequestFactories.get(settings))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .messageConverters(converters -> {
                    converters.removeIf(MappingJackson2HttpMessageConverter.class::isInstance);
                    converters.add(jsonConverter);
                })
                .build();
    }

    /**
     * JSON mapper scoped to this module only.
     *
     * <p>{@code ALWAYS} inclusion is intentional: the AI service's contract expects explicitly
     * {@code null} fields (for example {@code "priority": null}) to be present in the payload
     * rather than omitted. Unknown response properties are ignored so the AI service can add
     * fields without breaking this client.
     *
     * @return a mapper configured for the AI service's wire format
     */
    private ObjectMapper aiObjectMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .serializationInclusion(JsonInclude.Include.ALWAYS)
                .build();
    }
}
