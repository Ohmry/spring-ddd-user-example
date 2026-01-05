package io.github.ohmry.example.data;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public final class UserCreateRequest {
    public final String email;
    public final String name;
    public final String password;
}