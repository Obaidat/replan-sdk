package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Stage1Dto(

        @JsonProperty("statement") StatementDto statement,
        @JsonProperty("validation") ValidationDto validation) {
}
