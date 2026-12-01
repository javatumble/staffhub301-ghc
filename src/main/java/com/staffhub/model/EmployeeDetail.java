package com.staffhub.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmployeeDetail(
        Long id,
        Long departmentId,
        String fullName,
        String email,
        String jobTitle,
        EmploymentType employmentType,
        BigDecimal salary,
        boolean active,
        LocalDate hireDate
) {
        public EmployeeDetail withoutSalary() {
                return new EmployeeDetail(
                                id,
                                departmentId,
                                fullName,
                                email,
                                jobTitle,
                                employmentType,
                                null,
                                active,
                                hireDate
                );
        }
}