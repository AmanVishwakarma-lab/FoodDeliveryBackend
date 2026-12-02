package com.example.FoodDeliveryBackend.repository;

import com.example.FoodDeliveryBackend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository
        extends JpaRepository<Address, Long> {

    List<Address> findByUserId(Long userId);

    List<Address> findByUserIdAndDefaultAddressTrue(Long userId);
}