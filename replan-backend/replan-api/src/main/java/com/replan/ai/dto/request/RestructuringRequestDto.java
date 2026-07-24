package com.replan.ai.dto.request;

import lombok.Builder;

@Builder
public record RestructuringRequestDto(
        String reason,
        String type) {
}
