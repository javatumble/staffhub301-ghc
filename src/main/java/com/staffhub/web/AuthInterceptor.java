package com.staffhub.web;

import com.staffhub.model.AppRole;
import com.staffhub.model.AuthenticatedUser;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AuthInterceptor implements HandlerInterceptor {
    public static final String SESSION_USER_ATTRIBUTE = AuthInterceptor.class.getName() + ".user";
    public static final String REQUEST_USER_ATTRIBUTE = "staffhub.authenticatedUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        Object principal = session == null ? null : session.getAttribute(SESSION_USER_ATTRIBUTE);
        if (!(principal instanceof AuthenticatedUser user)) {
            throw new AuthenticationRequiredException();
        }

        String method = request.getMethod();
        boolean readOnlyMethod = "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);
        if (!readOnlyMethod && user.role() != AppRole.HR_ADMIN) {
            throw new AuthorizationDeniedException();
        }

        request.setAttribute(REQUEST_USER_ATTRIBUTE, user);
        return true;
    }
}