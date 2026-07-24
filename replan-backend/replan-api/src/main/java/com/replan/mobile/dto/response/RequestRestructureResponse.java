package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Builder
public class RequestRestructureResponse {
    private String requestId;
    private String status;
    private OffsetDateTime submittedAt;
    private String estimatedReviewTime;
    private String nextStepMessage;
}
