package com.Synergy.synergy.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalRevenue;

    private Long totalOrders;

    private Long totalCustomers;
}