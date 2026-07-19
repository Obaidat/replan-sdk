package com.replan.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthLogoutResponse {
    private String message;
}