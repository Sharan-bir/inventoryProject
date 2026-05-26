package com.Synergy.synergy.dto.dashboard;

import com.Synergy.synergy.entity.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderStatusCountResponse {

    private OrderStatus status;

    private Long count;
}