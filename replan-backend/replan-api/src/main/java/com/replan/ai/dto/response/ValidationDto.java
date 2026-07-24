package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ValidationDto(

        @JsonProperty("passed") Boolean passed,
        @JsonProperty("issues") List<String> issues) {

    public ValidationDto {
        issues = (issues == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(issues));
    }
}
