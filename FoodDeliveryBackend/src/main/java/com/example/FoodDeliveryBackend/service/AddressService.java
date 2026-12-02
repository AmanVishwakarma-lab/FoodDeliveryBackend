package com.example.FoodDeliveryBackend.service;

import com.example.FoodDeliveryBackend.dto.AddressRequest;
import com.example.FoodDeliveryBackend.dto.AddressResponse;
import com.example.FoodDeliveryBackend.entity.Address;
import com.example.FoodDeliveryBackend.entity.Role;
import com.example.FoodDeliveryBackend.entity.User;
import com.example.FoodDeliveryBackend.exception.ForbiddenException;
import com.example.FoodDeliveryBackend.exception.ResourceNotFoundException;
import com.example.FoodDeliveryBackend.repository.AddressRepository;
import com.example.FoodDeliveryBackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository) {

        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AddressResponse addAddress(
            AddressRequest request,
            String customerEmail) {

        User user = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ForbiddenException(
                    "Only customers can manage addresses");
        }

        if (request.isDefaultAddress()) {

            List<Address> oldDefaultAddresses =
                    addressRepository
                            .findByUserIdAndDefaultAddressTrue(
                                    user.getId());

            for (Address address : oldDefaultAddresses) {
                address.setDefaultAddress(false);
            }

            addressRepository.saveAll(oldDefaultAddresses);
        }

        Address address = new Address();

        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setLandmark(request.getLandmark());
        address.setDefaultAddress(request.isDefaultAddress());
        address.setUser(user);

        Address savedAddress =
                addressRepository.save(address);

        return toResponse(savedAddress);
    }

    public List<AddressResponse> getMyAddresses(
            String customerEmail) {

        User user = userRepository
                .findByEmail(customerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return addressRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AddressResponse toResponse(Address address) {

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
}