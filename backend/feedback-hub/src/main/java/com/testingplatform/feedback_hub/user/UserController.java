package com.testingplatform.feedback_hub.user;

import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserPublicResponse;
import com.testingplatform.feedback_hub.user.dto.UserResponse;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for retrieving authenticated user profile and public tester/developer details")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal SecurityUser currentUser) {
        if (currentUser == null || currentUser.getUser() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(userService.getUserByPublicId(currentUser.getUser().getPublicId()));
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<UserPublicResponse> getUserByPublicId(@PathVariable String publicId) {
        return ResponseEntity.ok(userService.getPublicUserByPublicId(publicId));
    }
}