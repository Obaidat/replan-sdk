package com.replan.cases.dto.request;

import com.replan.cases.enums.CasePriority;
import com.replan.cases.enums.CaseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCaseRequest {
    private CaseStatus status;
    private CasePriority priority;
}
