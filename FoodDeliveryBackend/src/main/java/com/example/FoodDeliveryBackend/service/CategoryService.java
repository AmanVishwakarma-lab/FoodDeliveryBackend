package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.CategoryRequest;
import com.example.FoodDeliveryBackend.dto.CategoryResponse;
import com.example.FoodDeliveryBackend.entity.Category;
import com.example.FoodDeliveryBackend.entity.Restaurant;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.repository.CategoryRepository;
import com.example.FoodDeliveryBackend.repository.RestaurantRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            RestaurantRepository restaurantRepository,
            UserRepository userRepository) {

        this.categoryRepository = categoryRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public CategoryResponse createCategory(
            CategoryRequest request,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (owner.getRole() != Role.RESTAURANT_OWNER) {
            throw new RuntimeException(
                    "Only restaurant owners can create categories");
        }

        Restaurant restaurant =
                restaurantRepository.findById(request.getRestaurantId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Restaurant not found"));

        if (!restaurant.getOwner().getId()
                .equals(owner.getId())) {

            throw new RuntimeException(
                    "You can only manage your own restaurant");
        }

        Category category = new Category();

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setRestaurant(restaurant);

        Category savedCategory =
                categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    public List<CategoryResponse> getCategoriesByRestaurant(
            Long restaurantId) {

        return categoryRepository
                .findByRestaurantId(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getRestaurant().getId()
        );
    }
}