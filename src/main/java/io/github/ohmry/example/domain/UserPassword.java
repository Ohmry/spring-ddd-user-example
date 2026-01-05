package io.github.ohmry.example.domain;

import io.github.ohmry.example.exception.PasswordPolicyViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.regex.Pattern;

public final class UserPassword {
    public final String value;

    public UserPassword(String value) {
        this.value = value;
    }

    public static UserPassword create(String rawPassword, PasswordEncoder encoder) {
        if (UserPassword.isInValidPassword(rawPassword)) {
            throw new PasswordPolicyViolationException();
        }
        return new UserPassword(encoder.encode(rawPassword));
    }

    private static boolean isInValidPassword(String rawPassword) {
        Pattern pattern3Type8 = Pattern.compile("^(?=(?:.*[A-Z]){1,})(?=(?:.*[a-z]){1,})(?=(?:.*[0-9]){1,})(?=(?:.*[!@#$%^&*(),.?\":{}|<>]){0,})[A-Za-z0-9!@#$%^&*(),.?\":{}|<>]{8,}$");
        Pattern pattern2Type10 = Pattern.compile("^(?:(?=.*[A-Z])(?=.*[a-z])|(?=.*[A-Z])(?=.*[0-9])|(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>])|(?=.*[a-z])(?=.*[0-9])|(?=.*[a-z])(?=.*[!@#$%^&*(),.?\":{}|<>])|(?=.*[0-9])(?=.*[!@#$%^&*(),.?\":{}|<>]))[A-Za-z0-9!@#$%^&*(),.?\":{}|<>]{10,}$");
        return !pattern3Type8.matcher(rawPassword).matches() && !pattern2Type10.matcher(rawPassword).matches();
    }
}
