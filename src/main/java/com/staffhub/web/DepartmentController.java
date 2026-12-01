package com.staffhub.web;

import com.staffhub.model.DepartmentSummary;
import com.staffhub.model.DepartmentRequest;
import com.staffhub.service.DepartmentService;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DepartmentSummary> getDepartments() {
        return departmentService.getDepartments();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DepartmentSummary> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        String location = request.getLocation() == null ? null : request.getLocation().trim();
        if (location != null && location.isEmpty()) {
            location = null;
        }

        DepartmentSummary created = departmentService.createDepartment(
                request.getCode(),
                request.getName().trim(),
                location
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{departmentId}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable long departmentId) {
        return departmentService.deleteDepartment(departmentId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}