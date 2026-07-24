package com.replan.employee.service;

import com.replan.employee.dto.request.UpdateProfileRequest;
import com.replan.employee.dto.response.EmployeeResponse;
import com.replan.common.ResourceNotFoundException;
import com.replan.employee.Employee;
import com.replan.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public EmployeeResponse getProfile(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with email " + email));
        return EmployeeResponse.from(employee);
    }

    @Transactional
    public EmployeeResponse updateProfile(String email, UpdateProfileRequest request) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with email " + email));

        if (request.getFullName() != null) employee.setFullName(request.getFullName());
        if (request.getPhone() != null) employee.setPhone(request.getPhone());
        if (request.getBranch() != null) employee.setBranch(request.getBranch());
        if (request.getJobTitle() != null) employee.setJobTitle(request.getJobTitle());
        if (request.getProfilePhoto() != null) employee.setProfilePhoto(request.getProfilePhoto());

        employeeRepository.save(employee);
        return EmployeeResponse.from(employee);
    }
}
