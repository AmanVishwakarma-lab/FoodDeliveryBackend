package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.FoodRequest;
import com.example.FoodDeliveryBackend.dto.FoodResponse;
import com.example.FoodDeliveryBackend.entity.Category;
import com.example.FoodDeliveryBackend.entity.Food;
import com.example.FoodDeliveryBackend.entity.Restaurant;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.exception.BadRequestException;
import com.example.FoodDeliveryBackend.exception.ForbiddenException;
import com.example.FoodDeliveryBackend.exception.ResourceNotFoundException;
import com.example.FoodDeliveryBackend.repository.CategoryRepository;
import com.example.FoodDeliveryBackend.repository.FoodRepository;
import com.example.FoodDeliveryBackend.repository.RestaurantRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public FoodService(
            FoodRepository foodRepository,
            RestaurantRepository restaurantRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.foodRepository = foodRepository;
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public FoodResponse createFood(
            FoodRequest request,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (owner.getRole() != Role.RESTAURANT_OWNER) {
            throw new ForbiddenException(
                    "Only restaurant owners can add food");
        }

        Restaurant restaurant =
                restaurantRepository.findById(request.getRestaurantId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Restaurant not found"));

        // Owner must own this restaurant
        if (!restaurant.getOwner().getId()
                .equals(owner.getId())) {

            throw new ForbiddenException(
                    "You can only manage your own restaurant");
        }

        Category category =
                categoryRepository.findById(request.getCategoryId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"));

        // Category must belong to the same restaurant
        if (!category.getRestaurant().getId()
                .equals(restaurant.getId())) {

            throw new BadRequestException(
                    "Category does not belong to this restaurant");
        }

        Food food = new Food();

        food.setName(request.getName());
        food.setDescription(request.getDescription());
        food.setPrice(request.getPrice());
        food.setImageUrl(request.getImageUrl());
        food.setVegetarian(request.isVegetarian());
        food.setAvailable(true);

        food.setRestaurant(restaurant);
        food.setCategory(category);

        Food savedFood = foodRepository.save(food);

        return toResponse(savedFood);
    }

    public List<FoodResponse> getFoodsByRestaurant(
            Long restaurantId) {

        return foodRepository
                .findByRestaurantIdAndAvailableTrue(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FoodResponse> getFoodsByCategory(
            Long categoryId) {

        return foodRepository
                .findByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FoodResponse toResponse(Food food) {

        return new FoodResponse(
                food.getId(),
                food.getName(),
                food.getDescription(),
                food.getPrice(),
                food.getImageUrl(),
                food.isVegetarian(),
                food.isAvailable(),
                food.getRestaurant().getId(),
                food.getCategory().getId()
        );
    }
}