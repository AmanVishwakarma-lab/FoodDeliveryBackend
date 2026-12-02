package com.example.FoodDeliveryBackend.dto;

import com.example.FoodDeliveryBackend.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long id;
    private Long restaurantId;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
    private AddressResponse deliveryAddress;

    public OrderResponse(
            Long id,
            Long restaurantId,
            BigDecimal totalAmount,
            OrderStatus status,
            LocalDateTime createdAt,
            List<OrderItemResponse> items,
            AddressResponse deliveryAddress) {

        this.id = id;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
        this.deliveryAddress = deliveryAddress;
    }

    public AddressResponse getDeliveryAddress() {
        return deliveryAddress;
    }

    public Long getId() {
        return id;
    }

    public Long getRestaurantId() {
        return restaurantId;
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

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public static class OrderItemResponse {

        private Long foodId;
        private String foodName;
        private Integer quantity;
        private BigDecimal price;

        public OrderItemResponse(
                Long foodId,
                String foodName,
                Integer quantity,
                BigDecimal price) {

            this.foodId = foodId;
            this.foodName = foodName;
            this.quantity = quantity;
            this.price = price;
        }

        public Long getFoodId() {
            return foodId;
        }

        public String getFoodName() {
            return foodName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }
    }
}