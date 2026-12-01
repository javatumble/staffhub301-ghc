package com.staffhub.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthSession(boolean authenticated, String username, AppRole role) {
}