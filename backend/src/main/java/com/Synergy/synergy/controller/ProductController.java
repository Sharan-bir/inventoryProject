package com.Synergy.synergy.controller;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.ProductDTO.*;
import com.Synergy.synergy.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product APIs")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {

        ApiResponse<ProductResponse> response =
                productService.createProduct(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction,

            @RequestParam(required = false) String search,

            @RequestParam(required = false) Long categoryId
    ) {

        ApiResponse<Page<ProductResponse>> response =
                productService.getAllProducts(
                        page,
                        size,
                        sortBy,
                        direction,
                        search,
                        categoryId
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by id")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @PathVariable Long id
    ) {

        ApiResponse<ProductResponse> response =
                productService.getProductById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update product")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request
    ) {

        ApiResponse<ProductResponse> response =
                productService.updateProduct(id, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getLowStockProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "50") int threshold
    ) {
        ApiResponse<Page<ProductResponse>> response =
                productService.getLowStockProducts(page, size, threshold);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/bulk-inventory")
    @Operation(summary = "Bulk update inventory quantities")
    public ResponseEntity<ApiResponse<Integer>> bulkUpdateInventory(
            @Valid @RequestBody BulkInventoryUpdateRequest request
    ) {
        ApiResponse<Integer> response = productService.bulkUpdateInventory(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    public ResponseEntity<ApiResponse<String>> deleteProduct(
            @PathVariable Long id
    ) {

        ApiResponse<String> response =
                productService.deleteProduct(id);

        return ResponseEntity.ok(response);
    }
}