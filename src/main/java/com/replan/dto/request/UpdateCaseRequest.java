package com.replan.dto.request;

import com.replan.model.enums.CasePriority;
import com.replan.model.enums.CaseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCaseRequest {
    private CaseStatus status;
    private CasePriority priority;
}
