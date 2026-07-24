package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Builder
public class LatestUpdateResponse {
    private String message;
    private OffsetDateTime lastUpdatedAt;
}
