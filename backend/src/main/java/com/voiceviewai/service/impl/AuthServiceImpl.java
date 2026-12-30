package com.voiceviewai.service.impl;

import com.voiceviewai.dto.request.LoginRequest;
import com.voiceviewai.dto.request.RegisterRequest;
import com.voiceviewai.dto.response.AuthResponse;
import com.voiceviewai.dto.response.UserProfileResponse;
import com.voiceviewai.entity.User;
import com.voiceviewai.entity.enums.Role;
import com.voiceviewai.exception.ConflictException;
import com.voiceviewai.repository.UserRepository;
import com.voiceviewai.security.CustomUserPrincipal;
import com.voiceviewai.security.JwtTokenProvider;
import com.voiceviewai.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .targetRole(request.getTargetRole())
                .experienceLevel(request.getExperienceLevel())
                .active(true)
                .build();

        User saved = userRepository.save(user);
        CustomUserPrincipal principal = new CustomUserPrincipal(saved);
        String token = jwtTokenProvider.generateToken(principal);

        return AuthResponse.builder()
                .accessToken(token)
                .expiresInMs(jwtTokenProvider.getExpirationMs())
                .user(UserProfileResponse.fromEntity(saved))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
        String token = jwtTokenProvider.generateToken(principal);

        return AuthResponse.builder()
                .accessToken(token)
                .expiresInMs(jwtTokenProvider.getExpirationMs())
                .user(UserProfileResponse.fromEntity(user))
                .build();
    }
}
