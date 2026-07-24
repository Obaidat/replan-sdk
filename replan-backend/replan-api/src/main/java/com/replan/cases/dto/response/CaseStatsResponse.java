package com.replan.cases.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CaseStatsResponse {
    private long totalOpen;
    private long awaitingDecision;
}
