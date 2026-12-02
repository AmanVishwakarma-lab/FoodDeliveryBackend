package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.Order;
import com.example.FoodDeliveryBackend.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);

    List<Order> findByDeliveryPartnerIdOrderByCreatedAtDesc(Long deliveryPartnerId);

    Page<Order> findByStatus(
            OrderStatus status,
            Pageable pageable);

    Page<Order> findByRestaurantId(
            Long restaurantId,
            Pageable pageable);

    Page<Order> findByCustomerId(
            Long customerId,
            Pageable pageable);

    Page<Order> findByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable);
}
