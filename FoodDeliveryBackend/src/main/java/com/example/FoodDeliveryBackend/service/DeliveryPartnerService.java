package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.DeliveryPartnerRequest;
import com.example.FoodDeliveryBackend.dto.DeliveryPartnerResponse;
import com.example.FoodDeliveryBackend.entity.DeliveryPartner;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.repository.DeliveryPartnerRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DeliveryPartnerService {

    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final UserRepository userRepository;

    public DeliveryPartnerService(
            DeliveryPartnerRepository deliveryPartnerRepository,
            UserRepository userRepository) {

        this.deliveryPartnerRepository = deliveryPartnerRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public DeliveryPartnerResponse registerPartner(
            DeliveryPartnerRequest request,
            String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (user.getRole() != Role.DELIVERY_PARTNER) {
            throw new RuntimeException(
                    "Only delivery partners can register");
        }

        if (deliveryPartnerRepository
                .findByUserId(user.getId())
                .isPresent()) {

            throw new RuntimeException(
                    "Delivery partner already registered");
        }

        DeliveryPartner partner = new DeliveryPartner();

        partner.setUser(user);
        partner.setVehicleType(request.getVehicleType());
        partner.setVehicleNumber(request.getVehicleNumber());
        partner.setAvailable(true);
        partner.setCreatedAt(LocalDateTime.now());

        DeliveryPartner saved =
                deliveryPartnerRepository.save(partner);

        return toResponse(saved);
    }

    public DeliveryPartnerResponse getMyProfile(
            String email) {

        DeliveryPartner partner =
                deliveryPartnerRepository
                        .findByUserEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Delivery partner profile not found"));

        return toResponse(partner);
    }

    private DeliveryPartnerResponse toResponse(
            DeliveryPartner partner) {

        User user = partner.getUser();

        return new DeliveryPartnerResponse(
                partner.getId(),
                user.getId(),
                user.getName(),
                user.getPhone(),
                partner.getVehicleType(),
                partner.getVehicleNumber(),
                partner.isAvailable()
        );
    }
}