package com.replan.dto.response;

import com.replan.model.RestructuringOrder;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class RestructuringOrderResponse {
    private Long id;
    private BigDecimal requestedInstallment;
    private Integer requestedTerm;
    private String hardshipType;
    private String customerReason;
    private LocalDateTime createdAt;

    public static RestructuringOrderResponse from(RestructuringOrder r) {
        if (r == null) return null;
        return RestructuringOrderResponse.builder()
                .id(r.getId())
                .requestedInstallment(r.getRequestedInstallment())
                .requestedTerm(r.getRequestedTerm())
                .hardshipType(r.getHardshipType().name())
                .customerReason(r.getCustomerReason())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
