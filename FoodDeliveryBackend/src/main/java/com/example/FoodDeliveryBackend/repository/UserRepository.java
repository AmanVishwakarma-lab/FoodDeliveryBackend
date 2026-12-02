package com.example.FoodDeliveryBackend.repository;


import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable);

    Page<User> findByEmailContainingIgnoreCase(
            String email,
            Pageable pageable);

    Page<User> findByRole(
            Role role,
            Pageable pageable);
}