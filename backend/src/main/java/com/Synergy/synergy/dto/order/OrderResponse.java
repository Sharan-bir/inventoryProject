package com.Synergy.synergy.dto.order;

import com.Synergy.synergy.entity.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long id;

    private String orderId;

    private Long customerId;

    private String customerName;

    private BigDecimal totalPrice;

    private String deliveryAddress;

    private OrderStatus status;

    private LocalDateTime deliveryDate;

    private String paymentStatus;

    private LocalDateTime paymentDueDate;

    private LocalDateTime createdAt;

    private List<OrderItemResponse> items;

    private List<OrderStatusHistoryResponse> statusHistory;
}