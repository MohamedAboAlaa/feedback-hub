package com.testingplatform.feedback_hub.user.dto;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;

import java.time.LocalDateTime;

public record UserResponse(
        String publicId,
        String email,
        String fullName,
        Role role,
        Integer points,
        LocalDateTime createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getPublicId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getPoints(),
                user.getCreatedAt()
        );
    }
}
