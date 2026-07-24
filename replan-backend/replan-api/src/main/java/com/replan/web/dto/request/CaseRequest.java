package com.replan.web.dto.request;

import com.replan.web.model.enums.CasePriority;
import com.replan.web.model.enums.CaseStatus;
import com.replan.web.model.enums.RestructuringType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseRequest {

    @NotNull private Long customerId;
    @NotNull private Long loanId;
    private Long assignedOfficerId;
    @NotNull private CaseStatus status;
    @NotNull private CasePriority priority;
    private RestructuringType restructuringType;
}