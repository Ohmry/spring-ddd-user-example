package io.github.ohmry.example.data;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public final class UserUpdateRequest {
    public String id;
    public String newName;
    public String newPassword;
}