package io.github.ohmry.example.controller;

import io.github.ohmry.example.data.ApiResponse;
import io.github.ohmry.example.exception.PasswordPolicyViolationException;
import io.github.ohmry.example.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class UserExceptionHandleController {
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse> handleUserNotFoundException(UserNotFoundException e) {
        ApiResponse response = new ApiResponse("1001", "User is not exists.", null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    @ExceptionHandler(PasswordPolicyViolationException.class)
    public ResponseEntity<ApiResponse> handlePasswordPolicyViolationException(PasswordPolicyViolationException e) {
        ApiResponse response = new ApiResponse("1002", "The password does not satisfy the required password rules.", null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
