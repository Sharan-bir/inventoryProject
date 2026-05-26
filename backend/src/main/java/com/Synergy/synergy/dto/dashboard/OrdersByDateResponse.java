package com.Synergy.synergy.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrdersByDateResponse {

    private String date;

    private Long totalOrders;
}