package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.DeliveryAssignmentRequest;
import com.example.FoodDeliveryBackend.dto.OrderRequest;
import com.example.FoodDeliveryBackend.dto.OrderResponse;
import com.example.FoodDeliveryBackend.dto.OrderStatusRequest;
import com.example.FoodDeliveryBackend.entity.OrderStatus;
import com.example.FoodDeliveryBackend.service.OrderService;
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
@RequestMapping("/api/orders")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(
        name = "Orders",
        description = "Order placement, tracking and management APIs"
)
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication) {

        OrderResponse response =
                orderService.placeOrder(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getCustomerOrders(
                        authentication.getName())
        );
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<List<OrderResponse>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getRestaurantOrders(
                        restaurantId,
                        authentication.getName()
                )
        );
    }
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusRequest request,
            Authentication authentication) {

        OrderResponse response =
                orderService.updateOrderStatus(
                        orderId,
                        request.getStatus(),
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/assign-delivery")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<OrderResponse> assignDeliveryPartner(
            @PathVariable Long orderId,
            @Valid @RequestBody DeliveryAssignmentRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.assignDeliveryPartner(
                        orderId,
                        request.getDeliveryPartnerId(),
                        authentication.getName()
                )
        );
    }

    @GetMapping("/delivery/my-orders")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<List<OrderResponse>> getMyDeliveryOrders(
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getDeliveryPartnerOrders(
                        authentication.getName()
                )
        );
    }

    @PutMapping("/{orderId}/delivery-status")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<OrderResponse> updateDeliveryStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.updateDeliveryStatus(
                        orderId,
                        status,
                        authentication.getName()
                )
        );
    }
}