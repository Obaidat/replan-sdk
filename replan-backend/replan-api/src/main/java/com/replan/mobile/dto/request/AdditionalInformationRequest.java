package com.replan.mobile.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdditionalInformationRequest {
    @NotBlank(message = "requestId is required")
    private String requestId;
}
