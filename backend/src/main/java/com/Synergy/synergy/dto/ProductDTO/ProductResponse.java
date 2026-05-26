package com.Synergy.synergy.dto.ProductDTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductResponse {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

    private String description;

    private BigDecimal price;

    private Integer quantity;

    private Long userId;

    private String userEmail;

    private LocalDateTime createdAt;
}