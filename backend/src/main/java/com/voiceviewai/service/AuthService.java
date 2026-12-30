package com.voiceviewai.service;

import com.voiceviewai.dto.request.LoginRequest;
import com.voiceviewai.dto.request.RegisterRequest;
import com.voiceviewai.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
