package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.FoodRequest;
import com.example.FoodDeliveryBackend.dto.FoodResponse;
import com.example.FoodDeliveryBackend.service.FoodService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@Tag(
        name = "Foods",
        description = "Food and menu management APIs"
)
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @PostMapping
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<FoodResponse> createFood(
            @Valid @RequestBody FoodRequest request,
            Authentication authentication) {

        FoodResponse response =
                foodService.createFood(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<FoodResponse>>
    getFoodsByRestaurant(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(
                foodService.getFoodsByRestaurant(restaurantId)
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<FoodResponse>>
    getFoodsByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                foodService.getFoodsByCategory(categoryId)
        );
    }
}