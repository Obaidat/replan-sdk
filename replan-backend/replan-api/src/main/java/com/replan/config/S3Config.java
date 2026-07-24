package com.replan.config;

import com.replan.cases.service.DocumentUrlService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * Registers an S3Presigner bean only when AWS_REGION is present in the
 * environment. Credentials (AWS_ACCESS_KEY_ID / AWS_SECRET_ACCESS_KEY) are
 * picked up automatically by the AWS SDK's default credential provider
 * chain — no custom wiring needed for those.
 *
 * When AWS is not configured (e.g. local development), no bean is
 * registered and DocumentUrlService falls back to returning mock paths.
 */
@Configuration
public class S3Config {

    @Bean
    public S3Presigner s3Presigner(@Value("${AWS_REGION:}") String region) {
        if (region == null || region.isBlank()) {
            return null;
        }
        return S3Presigner.builder()
                .region(Region.of(region))
                .build();
    }
}
