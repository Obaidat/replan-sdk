package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VoteDto(

        @JsonProperty("rule_name") String ruleName,
        @JsonProperty("level") String level,
        @JsonProperty("matched") List<String> matched,
        @JsonProperty("detail") String detail) {

    public VoteDto {
        matched = (matched == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(matched));
    }
}
