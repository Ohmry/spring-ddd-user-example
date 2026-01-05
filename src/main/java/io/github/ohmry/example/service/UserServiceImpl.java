package io.github.ohmry.example.service;

import io.github.ohmry.example.data.UserCreateRequest;
import io.github.ohmry.example.data.UserUpdateRequest;
import io.github.ohmry.example.domain.User;
import io.github.ohmry.example.entity.UserEntity;
import io.github.ohmry.example.exception.UserNotFoundException;
import io.github.ohmry.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    
    @Transactional
    @Override
    public User createUser(UserCreateRequest request) {
        User user = User.create(request.name, request.email, request.password, encoder);
        UserEntity entity = this.userRepository.save(user.toEntity());
        return User.from(entity);
    }
    
    @Override
    public User updateUserById(UserUpdateRequest request) {
        UserEntity entity = this.userRepository.findById(request.id).orElseThrow(UserNotFoundException::new);
        User user = User.from(entity);
        
        if (StringUtils.hasText(request.newName)) {
            user.updateName(request.newName);
        }
        
        if (StringUtils.hasText(request.newPassword)) {
            user.updatePassword(request.newPassword, encoder);
        }
        
        entity = this.userRepository.save(user.toEntity());
        return User.from(entity);
    }
    
    @Override
    public void deleteUserById(String id) {
        UserEntity entity = this.userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        this.userRepository.delete(entity);
    }
    
    @Override
    public User selectUserById(String id) {
        UserEntity entity = this.userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        return User.from(entity);
    }
}
