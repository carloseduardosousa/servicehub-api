package com.servicehub.api.web.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}
