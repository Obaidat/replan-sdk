package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PriorityDto(
        @JsonProperty("level") String level,
        @JsonProperty("votes") List<VoteDto> votes) {
    public PriorityDto {
        votes = (votes == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(votes));
    }
}
