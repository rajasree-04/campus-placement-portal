package com.placement.portal.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds) { }
