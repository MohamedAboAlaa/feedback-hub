package com.testingplatform.feedback_hub.auth.dto;

import com.testingplatform.feedback_hub.user.domain.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String publicId,
        String email,
        String fullName,
        Role role
) {}