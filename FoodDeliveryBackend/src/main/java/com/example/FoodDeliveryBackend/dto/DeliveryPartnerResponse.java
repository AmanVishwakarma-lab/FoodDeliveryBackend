package com.example.FoodDeliveryBackend.dto;

public class DeliveryPartnerResponse {

    private Long id;
    private Long userId;
    private String name;
    private String phone;
    private String vehicleType;
    private String vehicleNumber;
    private boolean available;

    public DeliveryPartnerResponse(
            Long id,
            Long userId,
            String name,
            String phone,
            String vehicleType,
            String vehicleNumber,
            boolean available) {

        this.id = id;
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public boolean isAvailable() {
        return available;
    }
}