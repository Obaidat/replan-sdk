package com.replan.dto.response;

import com.replan.model.CaseNote;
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

    public static NoteResponse from(CaseNote n) {
        return NoteResponse.builder()
                .id(n.getId())
                .content(n.getContent())
                .authorName(n.getAuthor().getFullName())
                .authorId(n.getAuthor().getId())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
