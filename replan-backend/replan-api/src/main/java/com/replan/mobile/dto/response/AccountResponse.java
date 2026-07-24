package com.replan.mobile.dto.response;

import com.replan.customer.CustomerAccount;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@Schema(description = "A customer-facing bank account shown on the mobile Home dashboard.")
public class AccountResponse {
    private String id;
    private String name;
    private String maskedNumber;
    private BigDecimal balance;
    private String currency;

    @Schema(description = "Lowercase, extendable: current | savings.", example = "current")
    private String type;

    public static AccountResponse from(CustomerAccount account) {
        return AccountResponse.builder()
                .id(String.valueOf(account.getId()))
                .name(account.getName())
                .maskedNumber(account.getMaskedNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .type(account.getType().name().toLowerCase())
                .build();
    }
}
