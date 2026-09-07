package com.testingplatform.feedback_hub.user;

import com.testingplatform.feedback_hub.common.exception.DuplicateResourceException;
import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;
import com.testingplatform.feedback_hub.user.dto.UserRegisterRequest;
import com.testingplatform.feedback_hub.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getUserByPublicId(String publicId) {
        User user = getUserEntityByPublicId(publicId);
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public UserPublicResponse getPublicUserByPublicId(String publicId) {
        User user = userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + publicId));

        if (user.getRole() == Role.ADMIN) {
            throw new ResourceNotFoundException("User not found with id: " + publicId);
        }

        return UserPublicResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public User getUserEntityByPublicId(String publicId) {
        return userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with publicId: " + publicId));
    }
}