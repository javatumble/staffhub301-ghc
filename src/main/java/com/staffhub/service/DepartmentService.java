package com.staffhub.service;

import com.staffhub.model.DepartmentSummary;
import com.staffhub.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<DepartmentSummary> getDepartments() {
        return departmentRepository.findAllWithEmployeeCounts();
    }

    public DepartmentSummary createDepartment(String code, String name, String location) {
        return departmentRepository.create(code, name, location);
    }

    public boolean deleteDepartment(long departmentId) {
        return departmentRepository.deleteById(departmentId);
    }
}