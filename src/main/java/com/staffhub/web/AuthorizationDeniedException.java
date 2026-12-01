package com.staffhub.web;

public class AuthorizationDeniedException extends RuntimeException {
    public AuthorizationDeniedException() {
        super("Your account has read-only access.");
    }
}