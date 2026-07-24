package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class TrackRequestResponse {
    private String loanName;
    private String applicationStatus;
    private String applicationReference;
    private LocalDate submittedDate;
    private String estimatedCompletion;
    private List<TimelineStepResponse> timeline;
    private LatestUpdateResponse latestUpdate;
    private List<String> whatsNext;
}
