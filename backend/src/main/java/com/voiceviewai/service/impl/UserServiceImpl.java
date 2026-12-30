package com.voiceviewai.service.impl;

import com.voiceviewai.dto.request.UpdateProfileRequest;
import com.voiceviewai.dto.response.UserProfileResponse;
import com.voiceviewai.entity.User;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.repository.UserRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {
        User user = getAuthenticatedUser();
        return UserProfileResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateCurrentUserProfile(UpdateProfileRequest request) {
        User user = getAuthenticatedUser();
        user.setFullName(request.getFullName().trim());
        user.setTargetRole(request.getTargetRole());
        user.setExperienceLevel(request.getExperienceLevel());
        user.setBio(request.getBio() != null ? request.getBio().trim() : null);

        User updated = userRepository.save(user);
        return UserProfileResponse.fromEntity(updated);
    }

    private User getAuthenticatedUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
    }
}
