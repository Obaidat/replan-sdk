package com.replan.ai.dto.request;

import lombok.Builder;


@Builder
public record DocumentDto(
        String type,
        String file) {
}
