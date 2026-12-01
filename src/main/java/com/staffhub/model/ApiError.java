package com.staffhub.model;

import java.util.Map;

public record ApiError(String message, Map<String, String> fieldErrors) {
}