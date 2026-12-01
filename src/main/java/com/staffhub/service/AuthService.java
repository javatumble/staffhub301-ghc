package com.staffhub.service;

import com.staffhub.model.AppRole;
import com.staffhub.model.AuthenticatedUser;
import com.staffhub.web.InvalidCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public AuthenticatedUser authenticate(String username, String password) {
        if ("hr".equals(username) && "hr123".equals(password)) {
            return new AuthenticatedUser("hr", AppRole.HR_ADMIN);
        }
        if ("viewer".equals(username) && "viewer123".equals(password)) {
            return new AuthenticatedUser("viewer", AppRole.VIEWER);
        }
        throw new InvalidCredentialsException();
    }
}