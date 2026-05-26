package com.Synergy.synergy.dto.order;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull
    private Long customerId;

    @NotEmpty
    private List<CreateOrderItemRequest> products;

    private String deliveryAddress;

    private String deliveryDate;

    private Boolean useCustomerAddress;
}