package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {
}