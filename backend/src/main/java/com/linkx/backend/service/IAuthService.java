package com.linkx.backend.service;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.response.UserResponse;

public interface IAuthService {

    UserResponse register(RegisterRequest request);

    UserResponse getCurrentUser();
}