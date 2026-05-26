package com.Synergy.synergy.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RevenueByDateResponse {
    private String date;
    private BigDecimal revenue;
}
