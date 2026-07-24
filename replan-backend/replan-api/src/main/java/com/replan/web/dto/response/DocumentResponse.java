package com.replan.web.dto.response;

import com.replan.web.model.Document;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "One of the case's 3 required documents: Salary Statement, Supporting Document, CRIF Document")
public class DocumentResponse {
    private Long id;
    private String name;
    private String status;

    @Schema(description = "URL the client can open to view the file. A short-lived signed URL when AWS S3 is configured, otherwise a mock path.")
    private String fileUrl;

    public static DocumentResponse from(Document d, String resolvedFileUrl) {
        return DocumentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .status(d.getStatus().name())
                .fileUrl(resolvedFileUrl)
                .build();
    }
}
