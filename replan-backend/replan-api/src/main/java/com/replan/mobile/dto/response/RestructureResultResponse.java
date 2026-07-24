package com.replan.mobile.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestructureResultResponse {
    private String requestId;
    private String status; // approved | rejected
    private OffsetDateTime decidedAt;
    private ApprovedTermsResponse approvedTerms;
    private RejectionResponse rejection;
}
