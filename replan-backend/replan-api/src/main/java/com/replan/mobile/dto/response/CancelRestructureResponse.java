package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class CancelRestructureResponse {
    private String applicationReference;
    private String status;
    private LocalDate cancellationDate;
}
