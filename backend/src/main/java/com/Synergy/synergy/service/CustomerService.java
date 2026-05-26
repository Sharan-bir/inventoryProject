package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.customer.*;
import com.Synergy.synergy.entity.Customer;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.exception.BadRequestException;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.CustomerRepository;
import com.Synergy.synergy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    public ApiResponse<CustomerResponse> createCustomer(
            CreateCustomerRequest request
    ) {

        User currentUser = getCurrentUser();

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number already exists");
        }

        Customer customer = Customer.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .gender(request.getGender())
                .dob(request.getDob())
                .user(currentUser)
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        return ApiResponse.success(
                "Customer created successfully",
                mapToResponse(savedCustomer),
                HttpStatus.CREATED.value()
        );
    }

    public ApiResponse<Page<CustomerResponse>> getAllCustomers(
            int page,
            int size,
            String sortBy,
            String direction,
            String search
    ) {

        User currentUser = getCurrentUser();

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Customer> customerPage;

        if (search != null && !search.isBlank()) {

            customerPage =
                    customerRepository
                            .findByUserAndIsActiveTrueAndFirstNameContainingIgnoreCaseOrUserAndIsActiveTrueAndEmailContainingIgnoreCase(
                                    currentUser,
                                    search,
                                    currentUser,
                                    search,
                                    pageable
                            );

        } else {

            customerPage =
                    customerRepository.findByUserAndIsActiveTrue(
                            currentUser,
                            pageable
                    );
        }

        Page<CustomerResponse> response =
                customerPage.map(this::mapToResponse);

        return ApiResponse.success(
                "Customers fetched successfully",
                response,
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<CustomerResponse> getCustomerById(Long id) {

        User currentUser = getCurrentUser();

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        if (!customer.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Customer not found");
        }

        return ApiResponse.success(
                "Customer fetched successfully",
                mapToResponse(customer),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<CustomerResponse> updateCustomer(
            Long id,
            UpdateCustomerRequest request
    ) {

        User currentUser = getCurrentUser();

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        if (!customer.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Customer not found");
        }

        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName());
        }

        if (request.getEmail() != null) {
            if (customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                throw new BadRequestException("Email already exists");
            }
            customer.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            if (customerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
                throw new BadRequestException("Phone number already exists");
            }
            customer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }

        if (request.getCity() != null) {
            customer.setCity(request.getCity());
        }

        if (request.getCountry() != null) {
            customer.setCountry(request.getCountry());
        }

        if (request.getGender() != null) {
            customer.setGender(request.getGender());
        }

        if (request.getDob() != null) {
            customer.setDob(request.getDob());
        }

        if (request.getIsActive() != null) {
            customer.setIsActive(request.getIsActive());
        }

        Customer updatedCustomer = customerRepository.save(customer);

        return ApiResponse.success(
                "Customer updated successfully",
                mapToResponse(updatedCustomer),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<String> deleteCustomer(Long id) {

        User currentUser = getCurrentUser();

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        if (!customer.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Customer not found");
        }

        customer.setIsActive(false);

        customerRepository.save(customer);

        return ApiResponse.success(
                "Customer deleted successfully",
                HttpStatus.OK.value()
        );
    }

    private CustomerResponse mapToResponse(Customer customer) {

        return CustomerResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .address(customer.getAddress())
                .city(customer.getCity())
                .country(customer.getCountry())
                .gender(customer.getGender())
                .isActive(customer.getIsActive())
                .dob(customer.getDob())
                .userId(customer.getUser().getId())
                .userEmail(customer.getUser().getEmail())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}