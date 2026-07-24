package com.replan.cases.service;

import com.replan.cases.Document;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.util.Optional;

/**
 * Resolves a Document's stored object key into a URL the client can
 * actually open.
 *
 * <p>When AWS S3 is configured (AWS_REGION + AWS_S3_BUCKET, with
 * AWS_ACCESS_KEY_ID / AWS_SECRET_ACCESS_KEY available to the AWS SDK's
 * default credential chain), this returns a short-lived, authenticated
 * pre-signed GET URL — see backend-integration-report.md §9, which called
 * for exactly this behavior in production.
 *
 * <p>Otherwise (e.g. local development without AWS credentials), it falls
 * back to returning the raw storage key as a mock relative path so the API
 * contract (a non-null fileUrl per document) is always satisfied.
 */
@Service
public class DocumentUrlService {

    private static final Duration PRESIGN_DURATION = Duration.ofMinutes(15);

    private final Optional<S3Presigner> s3Presigner;
    private final String bucket;

    public DocumentUrlService(Optional<S3Presigner> s3Presigner,
                               @Value("${AWS_S3_BUCKET:}") String bucket) {
        this.s3Presigner = s3Presigner;
        this.bucket = bucket;
    }

    public String resolveFileUrl(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return null;
        }

        if (s3Presigner.isPresent() && bucket != null && !bucket.isBlank()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(storageKey)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(PRESIGN_DURATION)
                    .getObjectRequest(getObjectRequest)
                    .build();

            return s3Presigner.get().presignGetObject(presignRequest).url().toString();
        }

        // AWS not configured — fall back to a mock, directly-referenced path.
        return storageKey.startsWith("/") ? storageKey : "/" + storageKey;
    }
}
