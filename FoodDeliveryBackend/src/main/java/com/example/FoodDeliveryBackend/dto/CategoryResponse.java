package com.example.FoodDeliveryBackend.dto;

public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private Long restaurantId;

    public CategoryResponse() {
    }

    public CategoryResponse(
            Long id,
            String name,
            String description,
            Long restaurantId) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.restaurantId = restaurantId;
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

    public Long getRestaurantId() {
        return restaurantId;
    }
}