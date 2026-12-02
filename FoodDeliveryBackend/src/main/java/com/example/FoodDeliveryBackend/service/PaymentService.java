package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.PaymentRequest;
import com.example.FoodDeliveryBackend.dto.PaymentResponse;
import com.example.FoodDeliveryBackend.entity.*;
import com.example.FoodDeliveryBackend.exception.BadRequestException;
import com.example.FoodDeliveryBackend.exception.ForbiddenException;
import com.example.FoodDeliveryBackend.exception.ResourceNotFoundException;
import com.example.FoodDeliveryBackend.repository.OrderRepository;
import com.example.FoodDeliveryBackend.repository.PaymentRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PaymentResponse makePayment(
            Long orderId,
            PaymentRequest request,
            String customerEmail) {

        User customer = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        // Order must belong to logged-in customer
        if (!order.getCustomer().getId()
                .equals(customer.getId())) {

            throw new ForbiddenException(
                    "You can only pay for your own orders");
        }

        // Prevent duplicate payment
        if (paymentRepository.findByOrderId(orderId)
                .isPresent()) {

            throw new BadRequestException(
                    "Payment already exists for this order");
        }

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(
                request.getPaymentMethod());

        if (request.getPaymentMethod()
                == PaymentMethod.CASH_ON_DELIVERY) {

            payment.setStatus(PaymentStatus.PENDING);

        } else {

            // Temporary simulated online payment
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId(
                    "TXN-" + UUID.randomUUID());

            payment.setPaidAt(LocalDateTime.now());
        }

        Payment savedPayment =
                paymentRepository.save(payment);

        return toResponse(savedPayment);
    }

    private PaymentResponse toResponse(
            Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getPaidAt()
        );
    }
}