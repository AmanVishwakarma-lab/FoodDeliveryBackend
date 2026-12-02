package com.example.FoodDeliveryBackend.dto;

import java.math.BigDecimal;

public class FoodResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private boolean vegetarian;
    private boolean available;
    private Long restaurantId;
    private Long categoryId;

    public FoodResponse() {
    }

    public FoodResponse(
            Long id,
            String name,
            String description,
            BigDecimal price,
            String imageUrl,
            boolean vegetarian,
            boolean available,
            Long restaurantId,
            Long categoryId) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.vegetarian = vegetarian;
        this.available = available;
        this.restaurantId = restaurantId;
        this.categoryId = categoryId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public boolean isAvailable() {
        return available;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getCategoryId() {
        return categoryId;
    }
}