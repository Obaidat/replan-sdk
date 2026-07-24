package com.replan.employee.dto.response;

import com.replan.employee.Employee;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class EmployeeResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String branch;
    private String jobTitle;
    private String profilePhoto;
    private String role;
    private LocalDateTime createdAt;

    public static EmployeeResponse from(Employee e) {
        return EmployeeResponse.builder()
                .id(e.getId())
                .fullName(e.getFullName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .branch(e.getBranch())
                .jobTitle(e.getJobTitle())
                .profilePhoto(e.getProfilePhoto())
                .role(e.getRole().name())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
