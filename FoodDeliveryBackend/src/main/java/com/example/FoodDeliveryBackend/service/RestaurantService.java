package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.RestaurantRequest;
import com.example.FoodDeliveryBackend.dto.RestaurantResponse;
import com.example.FoodDeliveryBackend.entity.Restaurant;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.exception.ForbiddenException;
import com.example.FoodDeliveryBackend.exception.ResourceNotFoundException;
import com.example.FoodDeliveryBackend.repository.RestaurantRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository,
            UserRepository userRepository) {

        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public RestaurantResponse createRestaurant(
            RestaurantRequest request,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (owner.getRole() != Role.RESTAURANT_OWNER) {
            throw new ForbiddenException(
                    "Only restaurant owners can create restaurants");
        }

        Restaurant restaurant = new Restaurant();

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setCity(request.getCity());
        restaurant.setPhone(request.getPhone());
        restaurant.setImageUrl(request.getImageUrl());

        restaurant.setActive(true);
        restaurant.setCreatedAt(LocalDateTime.now());

        restaurant.setOwner(owner);

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return toResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getActiveRestaurants() {

        return restaurantRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<RestaurantResponse> getRestaurantsByCity(
            String city) {

        return restaurantRepository.findByCityIgnoreCase(city)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RestaurantResponse toResponse(
            Restaurant restaurant) {

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getAddress(),
                restaurant.getCity(),
                restaurant.getPhone(),
                restaurant.getImageUrl(),
                restaurant.isActive(),
                restaurant.getOwner().getId()
        );
    }
}