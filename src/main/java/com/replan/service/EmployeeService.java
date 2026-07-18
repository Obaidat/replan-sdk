package com.replan.service;

import com.replan.dto.request.UpdateProfileRequest;
import com.replan.dto.response.EmployeeResponse;
import com.replan.model.Employee;
import com.replan.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeResponse getProfile(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return EmployeeResponse.from(employee);
    }

    @Transactional
    public EmployeeResponse updateProfile(String email, UpdateProfileRequest request) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFullName() != null) employee.setFullName(request.getFullName());
        if (request.getPhone() != null) employee.setPhone(request.getPhone());
        if (request.getBranch() != null) employee.setBranch(request.getBranch());
        if (request.getJobTitle() != null) employee.setJobTitle(request.getJobTitle());
        if (request.getProfilePhoto() != null) employee.setProfilePhoto(request.getProfilePhoto());

        employeeRepository.save(employee);
        return EmployeeResponse.from(employee);
    }
}
