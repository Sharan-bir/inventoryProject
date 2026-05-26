package com.Synergy.synergy.dto.order;

import com.Synergy.synergy.entity.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderStatusHistoryResponse {

    private OrderStatus status;

    private LocalDateTime statusDate;
}