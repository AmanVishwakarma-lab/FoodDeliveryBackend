package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository
        extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByCityIgnoreCase(String city);

    List<Restaurant> findByActiveTrue();

    Page<Restaurant> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable);

    Page<Restaurant> findByCityContainingIgnoreCase(
            String city,
            Pageable pageable);

    Page<Restaurant> findByActive(
            boolean active,
            Pageable pageable);
}