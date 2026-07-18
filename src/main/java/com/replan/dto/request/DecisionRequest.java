package com.replan.dto.request;

import com.replan.model.enums.DecisionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DecisionRequest {
    @NotNull private DecisionType decisionType;
    private String notes;
    private String committeeName;
}
