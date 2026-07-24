package com.replan.auth.dto.response;

import com.replan.employee.dto.response.EmployeeResponse;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthLoginResponse {
    private String token;
    private EmployeeResponse employee;
}
