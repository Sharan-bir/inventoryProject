package com.Synergy.synergy.dto.ProductDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BulkInventoryUpdateRequest {

    @Valid
    @NotNull(message = "Products list is required")
    private List<ProductUpdate> products;

    @Data
    public static class ProductUpdate {
        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "Quantity is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        private Integer quantity;
    }
}
