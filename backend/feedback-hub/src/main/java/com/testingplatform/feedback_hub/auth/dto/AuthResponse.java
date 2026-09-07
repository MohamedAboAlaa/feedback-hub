package com.testingplatform.feedback_hub.auth.dto;

import com.testingplatform.feedback_hub.user.domain.Role;

public record AuthResponse(
        String token,
        String publicId,
        String email,
        String fullName,
        Role role
) {}