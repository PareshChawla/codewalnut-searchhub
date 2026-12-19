package com.codewalnut.auth_service.dto;

public record LoginResponse(
    String accessToken,
    String role
) {}