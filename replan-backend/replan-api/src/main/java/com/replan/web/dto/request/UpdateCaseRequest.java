package com.replan.web.dto.request;

import com.replan.web.model.enums.CasePriority;
import com.replan.web.model.enums.CaseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCaseRequest {
    private CaseStatus status;
    private CasePriority priority;
}
