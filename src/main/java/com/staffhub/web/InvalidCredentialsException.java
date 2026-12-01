package com.staffhub.web;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("The username or password is incorrect.");
    }
}