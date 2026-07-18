package com.replan.dto.response;

import com.replan.model.Document;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DocumentResponse {
    private Long id;
    private String docName;
    private String docType;
    private String status;
    private LocalDateTime createdAt;

    public static DocumentResponse from(Document d) {
        return DocumentResponse.builder()
                .id(d.getId())
                .docName(d.getDocName())
                .docType(d.getDocType())
                .status(d.getStatus().name())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
