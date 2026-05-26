package com.Synergy.synergy.dto.order;

import com.Synergy.synergy.entity.enums.OrderStatus;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateOrderRequest {

    private String deliveryAddress;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Delivery date must be in yyyy-MM-dd format")
    private String deliveryDate;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Payment due date must be in yyyy-MM-dd format")
    private String paymentDueDate;

    @Pattern(regexp = "^(?i)(PAID|UNPAID)$", message = "Payment status must be PAID or UNPAID")
    private String paymentStatus;

    private OrderStatus status;
}