package com.replan.web.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthLoginResponse {
    private String token;
    private EmployeeResponse employee;
}
