package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    List<Category> findByRestaurantId(Long restaurantId);
}