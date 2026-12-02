package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.RegisterRequest;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {

        // 1. Check email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // 2. Create User entity
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // 3. Never store plain password
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // 4. New users are customers by default
        user.setRole(Role.CUSTOMER);

        // 5. Registration time
        user.setCreatedAt(LocalDateTime.now());

        // 6. Save to MySQL
        return userRepository.save(user);
    }


    public String login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return jwtService.generateToken(user);
    }
}