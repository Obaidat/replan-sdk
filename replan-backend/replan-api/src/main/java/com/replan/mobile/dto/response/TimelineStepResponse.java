package com.replan.mobile.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimelineStepResponse {
    private String title;
    private String status; // completed | current | upcoming

    private LocalDate date;
    private String description;
}
