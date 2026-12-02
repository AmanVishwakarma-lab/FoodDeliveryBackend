package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByRestaurantId(Long restaurantId);

    List<Food> findByCategoryId(Long categoryId);

    List<Food> findByRestaurantIdAndAvailableTrue(Long restaurantId);
}