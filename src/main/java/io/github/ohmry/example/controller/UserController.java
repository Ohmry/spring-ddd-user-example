package io.github.ohmry.example.controller;

import io.github.ohmry.example.data.ApiResponse;
import io.github.ohmry.example.data.UserCreateRequest;
import io.github.ohmry.example.data.UserUpdateRequest;
import io.github.ohmry.example.domain.User;
import io.github.ohmry.example.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class UserController {
    private final UserService userService;
    
    @PostMapping("/user")
    public ResponseEntity<ApiResponse> createUser(@RequestBody UserCreateRequest request) {
        User user = userService.createUser(request);
        ApiResponse response = ApiResponse.success(user);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{id}")
    public ResponseEntity<ApiResponse> selectUserById(@PathVariable String id) {
        User user = userService.selectUserById(id);
        ApiResponse response = ApiResponse.success(user);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/user")
    public ResponseEntity<ApiResponse> updateUser(@RequestBody UserUpdateRequest request) {
        User user = userService.updateUserById(request);
        ApiResponse response = ApiResponse.success(user);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/user")
    public ResponseEntity<ApiResponse> deleteUser(@RequestBody String id) {
        userService.deleteUserById(id);
        ApiResponse response = ApiResponse.success(null);
        return ResponseEntity.ok(response);
    }
}
