package com.onlineregistrationsystem.dto;

public record AuthResponse(Long userId, String phone, String email, String token) {}
