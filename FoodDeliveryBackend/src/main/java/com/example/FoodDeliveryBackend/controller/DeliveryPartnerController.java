package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.DeliveryPartnerRequest;
import com.example.FoodDeliveryBackend.dto.DeliveryPartnerResponse;
import com.example.FoodDeliveryBackend.service.DeliveryPartnerService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery-partners")
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(
        name = "Delivery Partners",
        description = "Delivery partner registration and order delivery APIs"
)
public class DeliveryPartnerController {

    private final DeliveryPartnerService deliveryPartnerService;

    public DeliveryPartnerController(
            DeliveryPartnerService deliveryPartnerService) {

        this.deliveryPartnerService = deliveryPartnerService;
    }

    @PostMapping("/register")
    public ResponseEntity<DeliveryPartnerResponse> register(
            @Valid @RequestBody DeliveryPartnerRequest request,
            Authentication authentication) {

        DeliveryPartnerResponse response =
                deliveryPartnerService.registerPartner(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<DeliveryPartnerResponse> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                deliveryPartnerService.getMyProfile(
                        authentication.getName()
                )
        );
    }
}