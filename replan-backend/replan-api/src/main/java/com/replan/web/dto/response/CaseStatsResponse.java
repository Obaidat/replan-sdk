package com.replan.web.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CaseStatsResponse {
    private long totalOpen;
    private long awaitingDecision;
}
