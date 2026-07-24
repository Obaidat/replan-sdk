package com.replan.mobile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@Schema(description = "Backs the mobile Home dashboard screen.")
public class HomeDashboardResponse {
    private String customerName;
    private String greeting;
    private String dateLabel;
    private BigDecimal totalBalance;
    private BigDecimal availableBalance;
    private BigDecimal monthlySpending;
    private String currency;
    private List<AccountResponse> accounts;
}
