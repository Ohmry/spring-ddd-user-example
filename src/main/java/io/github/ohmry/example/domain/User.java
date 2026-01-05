package io.github.ohmry.example.domain;

import io.github.ohmry.example.entity.UserEntity;
import lombok.Getter;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

@Getter
public final class User {
    private final String id;
    private String name;
    private final String email;
    private UserPassword password;
    
    private User(String id, String name, String email, UserPassword password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }
    
    private User(String name, String email, UserPassword password) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.password = password;
    }
    
    public void updatePassword(String rawPassword, PasswordEncoder encoder) {
        this.password = UserPassword.create(rawPassword, encoder);
    }
    
    public void updateName(String newName) {
        this.name = newName;
    }
    
    public UserEntity toEntity() {
        return new UserEntity(this.id, this.name, this.email, this.password.value);
    }
    
    public static User create(String name, String email, String rawPassword, PasswordEncoder encoder) {
        UserPassword userPassword = UserPassword.create(rawPassword, encoder);
        return new User(name, email, userPassword);
    }
    
    public static User from(UserEntity entity) {
        UserPassword userPassword = new UserPassword(entity.getPassword());
        return new User(entity.getId(), entity.getName(), entity.getEmail(), userPassword);
    }
}
