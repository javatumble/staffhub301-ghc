package com.staffhub.model;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeRequest {
    @NotNull(message = "Choose a department.")
    private Long departmentId;

    @NotBlank(message = "Employee name is required.")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters.")
    private String fullName;

    @NotBlank(message = "Email is required.")
    @Size(max = 120, message = "Email must be 120 characters or fewer.")
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+$", message = "Enter a valid email address.")
    private String email;

    @Size(max = 80, message = "Job title must be 80 characters or fewer.")
    private String jobTitle;

    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative.")
    private BigDecimal salary;

    private Boolean active;

    @NotNull(message = "Hire date is required.")
    @PastOrPresent(message = "Hire date cannot be in the future.")
    private LocalDate hireDate;

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
}