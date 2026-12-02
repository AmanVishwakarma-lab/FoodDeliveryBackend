package com.example.FoodDeliveryBackend.dto;

import com.example.FoodDeliveryBackend.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AdminOrderResponse {

    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long deliveryPartnerId;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public AdminOrderResponse(
            Long id,
            Long customerId,
            Long restaurantId,
            Long deliveryPartnerId,
            BigDecimal totalAmount,
            OrderStatus status,
            LocalDateTime createdAt) {

        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.deliveryPartnerId = deliveryPartnerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getDeliveryPartnerId() {
        return deliveryPartnerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}