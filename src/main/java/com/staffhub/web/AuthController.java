package com.staffhub.web;

import com.staffhub.model.AuthSession;
import com.staffhub.model.AuthenticatedUser;
import com.staffhub.model.LoginRequest;
import com.staffhub.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthSession login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        AuthenticatedUser user = authService.authenticate(request.getUsername(), request.getPassword());
        HttpSession existingSession = servletRequest.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }
        servletRequest.getSession(true).setAttribute(AuthInterceptor.SESSION_USER_ATTRIBUTE, user);
        return toResponse(user);
    }

    @GetMapping("/session")
    public AuthSession session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object principal = session == null ? null : session.getAttribute(AuthInterceptor.SESSION_USER_ATTRIBUTE);
        return principal instanceof AuthenticatedUser user
                ? toResponse(user)
                : new AuthSession(false, null, null);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    private AuthSession toResponse(AuthenticatedUser user) {
        return new AuthSession(true, user.username(), user.role());
    }
}