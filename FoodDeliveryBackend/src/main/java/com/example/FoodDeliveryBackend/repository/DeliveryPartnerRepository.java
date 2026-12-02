package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {

    Optional<DeliveryPartner> findByUserId(Long userId);

    Optional<DeliveryPartner> findByUserEmail(String email);

    List<DeliveryPartner> findByAvailableTrue();
}