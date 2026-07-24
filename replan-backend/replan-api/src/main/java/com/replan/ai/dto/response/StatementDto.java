package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StatementDto(

        @JsonProperty("employee_name") String employeeName,
        @JsonProperty("net_salary") BigDecimal netSalary,
        @JsonProperty("payment_date") LocalDate paymentDate,
        @JsonProperty("raw_extraction") Map<String, Object> rawExtraction) {

    public StatementDto {
        rawExtraction = (rawExtraction == null)
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(rawExtraction));
    }
}
