package com.staffhub.web;

import com.staffhub.model.EmployeeSummary;
import com.staffhub.model.EmployeeDetail;
import com.staffhub.model.EmployeeRequest;
import com.staffhub.model.AppRole;
import com.staffhub.model.AuthenticatedUser;
import com.staffhub.model.EmploymentType;
import com.staffhub.service.EmployeeService;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping(value = "/departments/{departmentId}/employees", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EmployeeSummary> getEmployees(
            @PathVariable long departmentId,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(required = false) Boolean active,
                @RequestParam(required = false) String search,
                @RequestAttribute(AuthInterceptor.REQUEST_USER_ATTRIBUTE) AuthenticatedUser user
    ) {
            List<EmployeeSummary> employees = employeeService.findByDepartment(
                departmentId,
                employmentType,
                active,
                search
            );
            return user.role() == AppRole.HR_ADMIN
                ? employees
                : employees.stream().map(EmployeeSummary::withoutSalary).toList();
    }

    @GetMapping(value = "/employees/{employeeId}", produces = MediaType.APPLICATION_JSON_VALUE)
            public ResponseEntity<EmployeeDetail> getEmployee(
                @PathVariable long employeeId,
                @RequestAttribute(AuthInterceptor.REQUEST_USER_ATTRIBUTE) AuthenticatedUser user
            ) {
        return employeeService.findById(employeeId)
                .map(employee -> user.role() == AppRole.HR_ADMIN ? employee : employee.withoutSalary())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/employees", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeDetail> createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(request));
    }

    @PutMapping(value = "/employees/{employeeId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeDetail> updateEmployee(
            @PathVariable long employeeId,
            @Valid @RequestBody EmployeeRequest request
    ) {
        return employeeService.update(employeeId, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/employees/{employeeId}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable long employeeId) {
        return employeeService.deleteById(employeeId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PatchMapping(value = "/employees/{employeeId}/active", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeSummary> toggleActive(@PathVariable long employeeId) {
        return employeeService.toggleActive(employeeId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}