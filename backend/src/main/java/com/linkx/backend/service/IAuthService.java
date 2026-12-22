package com.linkx.backend.service;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.request.UpdateProfileRequest;
import com.linkx.backend.dto.request.ChangePasswordRequest;
import com.linkx.backend.dto.response.UserResponse;
import com.linkx.backend.entity.User;

public interface IAuthService {

    UserResponse register(RegisterRequest request);

    UserResponse getCurrentUser();

    UserResponse updateProfile(UpdateProfileRequest request);

    boolean isUsernameAvailable(String username);

    void changePassword(ChangePasswordRequest request);

    User getAuthenticatedUser();
}