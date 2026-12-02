package com.example.FoodDeliveryBackend.dto;

import jakarta.validation.constraints.NotNull;

public class DeliveryAssignmentRequest {

    @NotNull(message = "Delivery partner ID is required")
    private Long deliveryPartnerId;

    public DeliveryAssignmentRequest() {
    }

    public Long getDeliveryPartnerId() {
        return deliveryPartnerId;
    }

    public void setDeliveryPartnerId(Long deliveryPartnerId) {
        this.deliveryPartnerId = deliveryPartnerId;
    }
}