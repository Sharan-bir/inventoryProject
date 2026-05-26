package com.Synergy.synergy.controller;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.customer.*;
import com.Synergy.synergy.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer APIs")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Create customer")
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request
    ) {

        ApiResponse<CustomerResponse> response =
                customerService.createCustomer(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all customers")
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> getAllCustomers(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction,

            @RequestParam(required = false) String search
    ) {

        ApiResponse<Page<CustomerResponse>> response =
                customerService.getAllCustomers(
                        page,
                        size,
                        sortBy,
                        direction,
                        search
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by id")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(
            @PathVariable Long id
    ) {

        ApiResponse<CustomerResponse> response =
                customerService.getCustomerById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update customer")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request
    ) {

        ApiResponse<CustomerResponse> response =
                customerService.updateCustomer(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete customer")
    public ResponseEntity<ApiResponse<String>> deleteCustomer(
            @PathVariable Long id
    ) {

        ApiResponse<String> response =
                customerService.deleteCustomer(id);

        return ResponseEntity.ok(response);
    }
}