package com.staffhub.web;

import com.staffhub.model.ApiError;
import javax.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
                exception.getBindingResult().getFieldErrors().forEach(error -> {
                        String code = error.getCode();
                        if (!fieldErrors.containsKey(error.getField()) || (code != null && code.startsWith("NotBlank"))) {
                                fieldErrors.put(error.getField(), error.getDefaultMessage());
                        }
                });
        return ResponseEntity.badRequest()
                .body(new ApiError("Please correct the highlighted fields.", fieldErrors));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiError> handleDuplicateKey(
            DuplicateKeyException exception,
            HttpServletRequest request
    ) {
        boolean employeeRequest = request.getRequestURI().contains("/api/employees");
        String field = employeeRequest ? "email" : "code";
        String message = employeeRequest
                ? "An employee with this email already exists."
                : "A department with this code already exists.";
        String fieldMessage = employeeRequest
                ? "This email is already in use."
                : "This department code is already in use.";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(message, Map.of(field, fieldMessage)));
    }

        @ExceptionHandler({AuthenticationRequiredException.class, InvalidCredentialsException.class})
        public ResponseEntity<ApiError> handleAuthentication(RuntimeException exception) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(new ApiError(exception.getMessage(), Map.of()));
        }

        @ExceptionHandler(AuthorizationDeniedException.class)
        public ResponseEntity<ApiError> handleAuthorization(AuthorizationDeniedException exception) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(new ApiError(exception.getMessage(), Map.of()));
        }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {
        if (request.getRequestURI().matches(".*/api/departments/\\d+")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiError(
                            "This department still has employees. Move or remove them before deleting the department.",
                            Map.of()
                    ));
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("The change conflicts with existing data.", Map.of()));
    }
}