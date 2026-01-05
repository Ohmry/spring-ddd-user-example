package io.github.ohmry.example.service;

import io.github.ohmry.example.data.UserCreateRequest;
import io.github.ohmry.example.data.UserUpdateRequest;
import io.github.ohmry.example.domain.User;

public interface UserService {
    User createUser(UserCreateRequest request);
    User updateUserById(UserUpdateRequest request);
    void deleteUserById(String id);
    User selectUserById(String id);
}
