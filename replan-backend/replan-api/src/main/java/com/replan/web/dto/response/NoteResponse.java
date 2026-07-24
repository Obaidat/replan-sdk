package com.replan.web.dto.response;

import com.replan.web.model.CaseNote;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteResponse {
    private Long id;
    private String content;
    private String authorName;
    private Long authorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean edited;

    public static NoteResponse from(CaseNote n) {
        return NoteResponse.builder()
                .id(n.getId())
                .content(n.getContent())
                .authorName(n.getAuthor().getFullName())
                .authorId(n.getAuthor().getId())
                .createdAt(n.getCreatedAt())
                .updatedAt(n.getUpdatedAt())
                .edited(n.getUpdatedAt() != null)
                .build();
    }
}
