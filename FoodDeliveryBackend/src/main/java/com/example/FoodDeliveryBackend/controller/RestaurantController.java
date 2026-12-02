package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.RestaurantRequest;
import com.example.FoodDeliveryBackend.dto.RestaurantResponse;
import com.example.FoodDeliveryBackend.service.RestaurantService;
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
@RequestMapping("/api/restaurants")
@Tag(
        name = "Restaurants",
        description = "Restaurant listing and management APIs"
)
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(
            RestaurantService restaurantService) {

        this.restaurantService = restaurantService;
    }

    @PostMapping
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            Authentication authentication) {

        RestaurantResponse response =
                restaurantService.createRestaurant(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>>
    getActiveRestaurants() {

        return ResponseEntity.ok(
                restaurantService.getActiveRestaurants()
        );
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<List<RestaurantResponse>>
    getRestaurantsByCity(
            @PathVariable String city) {

        return ResponseEntity.ok(
                restaurantService
                        .getRestaurantsByCity(city)
        );
    }
}