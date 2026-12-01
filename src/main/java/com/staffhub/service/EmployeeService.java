package com.staffhub.service;

import com.staffhub.model.EmployeeSummary;
import com.staffhub.model.EmployeeDetail;
import com.staffhub.model.EmployeeRequest;
import com.staffhub.model.EmploymentType;
import com.staffhub.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeSummary> findByDepartment(
            long departmentId,
            EmploymentType employmentType,
            Boolean active,
            String search
    ) {
        return employeeRepository.findByDepartment(departmentId, employmentType, active, search);
    }

    public Optional<EmployeeSummary> toggleActive(long employeeId) {
        return employeeRepository.toggleActive(employeeId);
    }

    public Optional<EmployeeDetail> findById(long employeeId) {
        return employeeRepository.findById(employeeId);
    }

    public EmployeeDetail create(EmployeeRequest request) {
        normalize(request);
        return employeeRepository.create(request);
    }

    public Optional<EmployeeDetail> update(long employeeId, EmployeeRequest request) {
        normalize(request);
        return employeeRepository.update(employeeId, request);
    }

    public boolean deleteById(long employeeId) {
        return employeeRepository.deleteById(employeeId);
    }

    private void normalize(EmployeeRequest request) {
        request.setFullName(request.getFullName().trim());
        request.setEmail(request.getEmail().trim());
        String jobTitle = request.getJobTitle();
        request.setJobTitle(jobTitle == null || jobTitle.isBlank() ? null : jobTitle.trim());
        if (request.getEmploymentType() == null) {
            request.setEmploymentType(EmploymentType.FULL_TIME);
        }
        if (request.getActive() == null) {
            request.setActive(true);
        }
    }
}