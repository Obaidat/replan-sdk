package com.replan.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CaseStatsResponse {
    private long totalOpen;
    private long awaitingDecision;
}
