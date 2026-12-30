package com.voiceviewai.service;

import com.voiceviewai.dto.request.UpdateProfileRequest;
import com.voiceviewai.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getCurrentUserProfile();

    UserProfileResponse updateCurrentUserProfile(UpdateProfileRequest request);
}
