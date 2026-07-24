package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdditionalInformationResponse {
    private String requestId;
    private String status;
}
