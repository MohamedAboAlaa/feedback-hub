package com.testingplatform.feedback_hub.user.dto;

import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;

public record UserPublicResponse(
        String publicId,
        String fullName,
        Role role,
        Integer points
) {
    public static UserPublicResponse fromEntity(User user) {
        return new UserPublicResponse(
                user.getPublicId(),
                user.getFullName(),
                user.getRole(),
                user.getPoints()
        );
    }
}