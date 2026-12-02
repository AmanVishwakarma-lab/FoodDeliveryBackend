package com.example.FoodDeliveryBackend.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@Tag(
        name = "User",
        description = "Authenticated user APIs"
)
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    @GetMapping("/profile")
    public String profile(Authentication authentication) {
        return "Welcome " + authentication.getName();
    }
}