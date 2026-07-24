package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AIResponse(

        @JsonProperty("case_id") Long caseId,
        @JsonProperty("application_number") String applicationNumber,
        @JsonProperty("status") String status,
        @JsonProperty("stage1") Stage1Dto stage1,
        @JsonProperty("stage2") Stage2Dto stage2,
        @JsonProperty("generated_at") Instant generatedAt) {
}
