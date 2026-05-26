package com.Synergy.synergy.dto.invoice;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class InvoiceResponse {

    private Long id;

    private Long orderId;

    private String orderNumber;

    private String customerName;

    private String invoiceNumber;

    private LocalDateTime invoiceDate;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;
}
