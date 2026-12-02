package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.AddressRequest;
import com.example.FoodDeliveryBackend.dto.AddressResponse;
import com.example.FoodDeliveryBackend.service.AddressService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@PreAuthorize("hasRole('CUSTOMER')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(
        name = "Addresses",
        description = "Customer delivery address APIs"
)
public class AddressController {

    private final AddressService addressService;

    public AddressController(
            AddressService addressService) {

        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            @Valid @RequestBody AddressRequest request,
            Authentication authentication) {

        AddressResponse response =
                addressService.addAddress(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>>
    getMyAddresses(
            Authentication authentication) {

        return ResponseEntity.ok(
                addressService.getMyAddresses(
                        authentication.getName())
        );
    }
}