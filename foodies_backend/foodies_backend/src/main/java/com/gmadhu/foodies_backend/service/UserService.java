package com.gmadhu.foodies_backend.service;

import com.gmadhu.foodies_backend.dto.UserRequest;
import com.gmadhu.foodies_backend.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(UserRequest request);

    String findByUserId();
}