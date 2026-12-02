package com.example.FoodDeliveryBackend.dto;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String description;
    private String address;
    private String city;
    private String phone;
    private String imageUrl;
    private boolean active;
    private Long ownerId;

    public RestaurantResponse() {
    }

    public RestaurantResponse(
            Long id,
            String name,
            String description,
            String address,
            String city,
            String phone,
            String imageUrl,
            boolean active,
            Long ownerId) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.phone = phone;
        this.imageUrl = imageUrl;
        this.active = active;
        this.ownerId = ownerId;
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

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getPhone() {
        return phone;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public Long getOwnerId() {
        return ownerId;
    }
}