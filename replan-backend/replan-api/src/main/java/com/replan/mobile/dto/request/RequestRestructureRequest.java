package com.replan.mobile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "POST /requestRestructure body.")
public class RequestRestructureRequest {

    @NotNull(message = "loanId is required")
    @Schema(description = "Necessary addition to the documented contract: the backend can't create a "
            + "restructuring request without knowing which loan it's for. BACKEND_REQUIREMENTS.md Feature 4 "
            + "explicitly notes this field was intentionally left out only because the app has no "
            + "loan-selection UI yet, not because the backend doesn't need it.")
    private Long loanId;

    @NotBlank(message = "restructuringType is required")
    private String restructuringType;

    @NotBlank(message = "reasonOfRestructure is required")
    private String reasonOfRestructure;
}
