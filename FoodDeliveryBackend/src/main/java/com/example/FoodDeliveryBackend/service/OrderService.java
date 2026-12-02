package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.AddressResponse;
import com.example.FoodDeliveryBackend.dto.OrderRequest;
import com.example.FoodDeliveryBackend.dto.OrderResponse;
import com.example.FoodDeliveryBackend.entity.*;
import com.example.FoodDeliveryBackend.exception.ForbiddenException;
import com.example.FoodDeliveryBackend.exception.ResourceNotFoundException;
import com.example.FoodDeliveryBackend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;
    private final AddressRepository addressRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            FoodRepository foodRepository,
            AddressRepository addressRepository,
            DeliveryPartnerRepository deliveryPartnerRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
        this.addressRepository=addressRepository;
        this.deliveryPartnerRepository=deliveryPartnerRepository;
    }

    @Transactional
    public OrderResponse placeOrder(
            OrderRequest request,
            String customerEmail) {

        User customer = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new RuntimeException(
                    "Only customers can place orders");
        }

        Restaurant restaurant =
                restaurantRepository
                        .findById(request.getRestaurantId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Restaurant not found"));




        Address deliveryAddress =
                addressRepository.findById(request.getAddressId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Address not found"));

        if (!deliveryAddress.getUser().getId()
                .equals(customer.getId())) {

            throw new ForbiddenException(
                    "You can only use your own address");
        }


        Order order = new Order();

        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(deliveryAddress);
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderRequest.OrderItemRequest itemRequest
                : request.getItems()) {

            Food food = foodRepository
                    .findById(itemRequest.getFoodId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Food not found: "
                                            + itemRequest.getFoodId()));

            if (!food.isAvailable()) {
                throw new RuntimeException(
                        "Food is currently unavailable: "
                                + food.getName());
            }

            if (!food.getRestaurant().getId()
                    .equals(restaurant.getId())) {

                throw new RuntimeException(
                        "Food does not belong to this restaurant");
            }

            BigDecimal itemTotal =
                    food.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            itemRequest.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setFood(food);
            orderItem.setQuantity(itemRequest.getQuantity());

            // Price at the time of ordering
            orderItem.setPrice(food.getPrice());

            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setItems(orderItems);

        Order savedOrder =
                orderRepository.save(order);

        return toResponse(savedOrder);
    }

    public List<OrderResponse> getCustomerOrders(
            String customerEmail) {

        User customer = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customer.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(Order order) {

        List<OrderResponse.OrderItemResponse> items =
                order.getItems()
                        .stream()
                        .map(item ->
                                new OrderResponse.OrderItemResponse(
                                        item.getFood().getId(),
                                        item.getFood().getName(),
                                        item.getQuantity(),
                                        item.getPrice()
                                ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getRestaurant().getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items,
                addressToResponse(order.getDeliveryAddress())
        );
    }

    private AddressResponse addressToResponse(Address address) {

        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getLandmark(),
                address.isDefaultAddress()
        );
    }

    public List<OrderResponse> getRestaurantOrders(
            Long restaurantId,
            String ownerEmail) {

        User owner = userRepository
                .findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Restaurant restaurant = restaurantRepository
                .findById(restaurantId)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));

        if (!restaurant.getOwner().getId()
                .equals(owner.getId())) {

            throw new RuntimeException(
                    "You can only view orders of your own restaurant");
        }

        return orderRepository
                .findByRestaurantIdOrderByCreatedAtDesc(
                        restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus,
            String ownerEmail) {

        User owner = userRepository
                .findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        Restaurant restaurant = order.getRestaurant();

        // Check that logged-in owner owns this restaurant
        if (!restaurant.getOwner().getId()
                .equals(owner.getId())) {

            throw new RuntimeException(
                    "You can only manage orders of your own restaurant");
        }

        OrderStatus currentStatus = order.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new RuntimeException(
                    "Invalid order status transition: "
                            + currentStatus
                            + " -> "
                            + newStatus);
        }

        order.setStatus(newStatus);

        Order savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }
    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next) {

        return switch (current) {

            case PLACED ->
                    next == OrderStatus.CONFIRMED
                            || next == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    next == OrderStatus.PREPARING
                            || next == OrderStatus.CANCELLED;

            case PREPARING ->
                    next == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    next == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED ->
                    false;
        };
    }

    @Transactional
    public OrderResponse assignDeliveryPartner(
            Long orderId,
            Long deliveryPartnerId,
            String ownerEmail) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                     new ResourceNotFoundException("Order not found"));


        DeliveryPartner partner =
                deliveryPartnerRepository.findById(deliveryPartnerId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Delivery partner not found"));


        if (!order.getRestaurant()
                .getOwner()
                .getId()
                .equals(owner.getId())) {

            throw new RuntimeException(
                    "You can only assign delivery partner to your own restaurant orders");
        }


        if (!partner.isAvailable()) {
            throw new RuntimeException(
                    "Delivery partner is not available");
        }

        if (order.getStatus() != OrderStatus.PREPARING) {
            throw new RuntimeException(
                    "Delivery partner can only be assigned when order is PREPARING");
        }

        if (order.getDeliveryPartner() != null) {
            throw new RuntimeException(
                    "Delivery partner already assigned");
        }

        order.setDeliveryPartner(partner);

        // Partner is now busy
        partner.setAvailable(false);
        deliveryPartnerRepository.save(partner);

        Order savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }

    public List<OrderResponse> getDeliveryPartnerOrders(
            String email) {

        DeliveryPartner partner =
                deliveryPartnerRepository
                        .findByUserEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Delivery partner profile not found"));

        return orderRepository
                .findByDeliveryPartnerIdOrderByCreatedAtDesc(
                        partner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateDeliveryStatus(
            Long orderId,
            OrderStatus newStatus,
            String deliveryPartnerEmail) {

        DeliveryPartner partner =
                deliveryPartnerRepository
                        .findByUserEmail(deliveryPartnerEmail)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Delivery partner profile not found"));

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        // Check whether this order is assigned to this partner
        if (order.getDeliveryPartner() == null ||
                !order.getDeliveryPartner()
                        .getId()
                        .equals(partner.getId())) {

            throw new RuntimeException(
                    "This order is not assigned to you");
        }

        // Delivery partner can only perform these transitions
        if (order.getStatus() == OrderStatus.PREPARING
                && newStatus == OrderStatus.OUT_FOR_DELIVERY) {

            order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        } else if (order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                && newStatus == OrderStatus.DELIVERED) {

            order.setStatus(OrderStatus.DELIVERED);

            // Partner becomes available again
            partner.setAvailable(true);
            deliveryPartnerRepository.save(partner);

        } else {

            throw new RuntimeException(
                    "Invalid delivery status transition: "
                            + order.getStatus()
                            + " -> "
                            + newStatus);
        }

        Order savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }
}