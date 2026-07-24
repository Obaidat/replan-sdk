package com.replan.cases.dto.request;

import com.replan.cases.enums.CasePriority;
import com.replan.cases.enums.CaseStatus;
import com.replan.cases.enums.RestructuringType;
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