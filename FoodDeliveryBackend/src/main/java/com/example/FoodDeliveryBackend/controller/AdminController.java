package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.AdminOrderResponse;
import com.example.FoodDeliveryBackend.dto.AdminRestaurantResponse;
import com.example.FoodDeliveryBackend.dto.AdminUserResponse;
import com.example.FoodDeliveryBackend.entity.*;
import com.example.FoodDeliveryBackend.repository.OrderRepository;
import com.example.FoodDeliveryBackend.repository.RestaurantRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(
        name = "Admin",
        description = "Administrator management APIs"
)
public class AdminController {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public AdminController(UserRepository userRepository,RestaurantRepository restaurantRepository
    ,OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.restaurantRepository=restaurantRepository;
        this.orderRepository=orderRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<Page<AdminUserResponse>> getAllUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage;

        if (role != null) {
            userPage = userRepository.findByRole(role, pageable);

        } else if (name != null && !name.isBlank()) {
            userPage = userRepository
                    .findByNameContainingIgnoreCase(name, pageable);

        } else if (email != null && !email.isBlank()) {
            userPage = userRepository
                    .findByEmailContainingIgnoreCase(email, pageable);

        } else {
            userPage = userRepository.findAll(pageable);
        }

        Page<AdminUserResponse> response = userPage.map(user ->
                new AdminUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()
                )
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/restaurants")
    public ResponseEntity<Page<AdminRestaurantResponse>> getAllRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Restaurant> restaurantPage;

        if (active != null) {
            restaurantPage =
                    restaurantRepository.findByActive(active, pageable);

        } else if (name != null && !name.isBlank()) {
            restaurantPage =
                    restaurantRepository
                            .findByNameContainingIgnoreCase(name, pageable);

        } else if (city != null && !city.isBlank()) {
            restaurantPage =
                    restaurantRepository
                            .findByCityContainingIgnoreCase(city, pageable);

        } else {
            restaurantPage =
                    restaurantRepository.findAll(pageable);
        }

        Page<AdminRestaurantResponse> response =
                restaurantPage.map(restaurant ->
                        new AdminRestaurantResponse(
                                restaurant.getId(),
                                restaurant.getName(),
                                restaurant.getDescription(),
                                restaurant.getAddress(),
                                restaurant.getCity(),
                                restaurant.getPhone(),
                                restaurant.getImageUrl(),
                                restaurant.isActive(),
                                restaurant.getOwner().getId()
                        )
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/restaurants/{restaurantId}/status")
    public ResponseEntity<AdminRestaurantResponse>
    updateRestaurantStatus(
            @PathVariable Long restaurantId,
            @RequestParam boolean active) {

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Restaurant not found"));

        restaurant.setActive(active);

        Restaurant saved =
                restaurantRepository.save(restaurant);

        AdminRestaurantResponse response =
                new AdminRestaurantResponse(
                        saved.getId(),
                        saved.getName(),
                        saved.getDescription(),
                        saved.getAddress(),
                        saved.getCity(),
                        saved.getPhone(),
                        saved.getImageUrl(),
                        saved.isActive(),
                        saved.getOwner().getId()
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/orders")
    public ResponseEntity<Page<AdminOrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Order> orderPage;

        if (status != null) {

            orderPage = orderRepository.findByStatus(
                    status, pageable);

        } else if (restaurantId != null) {

            orderPage = orderRepository.findByRestaurantId(
                    restaurantId, pageable);

        } else if (customerId != null) {

            orderPage = orderRepository.findByCustomerId(
                    customerId, pageable);

        } else if (startDate != null && endDate != null) {

            orderPage = orderRepository.findByCreatedAtBetween(
                    startDate, endDate, pageable);

        } else {

            orderPage = orderRepository.findAll(pageable);
        }

        Page<AdminOrderResponse> response =
                orderPage.map(order ->
                        new AdminOrderResponse(
                                order.getId(),
                                order.getCustomer().getId(),
                                order.getRestaurant().getId(),
                                order.getDeliveryPartner() != null
                                        ? order.getDeliveryPartner().getId()
                                        : null,
                                order.getTotalAmount(),
                                order.getStatus(),
                                order.getCreatedAt()
                        )
                );

        return ResponseEntity.ok(response);
    }

}