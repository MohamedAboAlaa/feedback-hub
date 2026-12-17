package com.testingplatform.feedback_hub.auth;

import com.testingplatform.feedback_hub.auth.dto.AuthRequest;
import com.testingplatform.feedback_hub.auth.dto.AuthResponse;
import com.testingplatform.feedback_hub.auth.dto.RefreshTokenRequest;
import com.testingplatform.feedback_hub.common.exception.DuplicateResourceException;
import com.testingplatform.feedback_hub.common.exception.ResourceNotFoundException;
import com.testingplatform.feedback_hub.common.security.JwtUtils;
import com.testingplatform.feedback_hub.user.UserRepository;
import com.testingplatform.feedback_hub.user.domain.Role;
import com.testingplatform.feedback_hub.user.domain.User;
import com.testingplatform.feedback_hub.user.dto.UserRegisterRequest;
import com.testingplatform.feedback_hub.user.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email [%s] already exists".formatted(request.email()));
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.USER)
                .points(0)
                .build();

        User savedUser = userRepository.save(user);

        return generateAuthResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.email()));

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken rotatedFrom = refreshTokenService.rotateRefreshToken(request.refreshToken());
        User user = rotatedFrom.getUser();
        return generateAuthResponse(user);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revokeToken(request.refreshToken());
    }

    private AuthResponse generateAuthResponse(User user) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("publicId", user.getPublicId());
        extraClaims.put("role", user.getRole().name());

        String accessToken = jwtUtils.generateToken(extraClaims, new SecurityUser(user));
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getPublicId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole()
        );
    }
}