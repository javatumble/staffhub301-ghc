package com.staffhub.web;

public class AuthenticationRequiredException extends RuntimeException {
    public AuthenticationRequiredException() {
        super("Sign in to access StaffHub.");
    }
}