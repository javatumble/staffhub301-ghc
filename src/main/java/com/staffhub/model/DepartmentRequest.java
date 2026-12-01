package com.staffhub.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class DepartmentRequest {
    @NotBlank(message = "Department code is required.")
    @Pattern(regexp = "^[A-Z0-9]{2,8}$", message = "Use 2 to 8 uppercase letters or digits.")
    private String code;

    @NotBlank(message = "Department name is required.")
    @Size(min = 2, max = 80, message = "Name must be between 2 and 80 characters.")
    private String name;

    @Size(max = 100, message = "Location must be 100 characters or fewer.")
    private String location;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}