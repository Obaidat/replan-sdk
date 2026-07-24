package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Stage2Dto(

        @JsonProperty("scenarios") List<ScenarioDto> scenarios,
        @JsonProperty("priority") PriorityDto priority) {

    public Stage2Dto {
        scenarios = (scenarios == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(scenarios));
    }
}
