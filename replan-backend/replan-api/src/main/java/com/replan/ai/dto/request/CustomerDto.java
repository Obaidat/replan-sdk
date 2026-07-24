package com.replan.ai.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;


@Builder
public record CustomerDto(

        Long id,
        String name,
        String nationalId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate birthDate,
        String employer,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal monthlySalary,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal netSalary,
        String email,
        String phone) {
}
