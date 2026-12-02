package com.example.FoodDeliveryBackend.dto;

public class AddressResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String addressLine;
    private String city;
    private String state;
    private String postalCode;
    private String landmark;
    private boolean defaultAddress;

    public AddressResponse(
            Long id,
            String fullName,
            String phone,
            String addressLine,
            String city,
            String state,
            String postalCode,
            String landmark,
            boolean defaultAddress) {

        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.addressLine = addressLine;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.landmark = landmark;
        this.defaultAddress = defaultAddress;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getLandmark() {
        return landmark;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}