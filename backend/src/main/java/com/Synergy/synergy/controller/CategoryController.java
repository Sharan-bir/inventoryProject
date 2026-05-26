package com.Synergy.synergy.controller;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.Category.*;
import com.Synergy.synergy.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Category", description = "Category APIs")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request
    ) {

        ApiResponse<CategoryResponse> response =
                categoryService.createCategory(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {

        ApiResponse<List<CategoryResponse>> response =
                categoryService.getAllCategories();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by id")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
            @PathVariable Long id
    ) {

        ApiResponse<CategoryResponse> response =
                categoryService.getCategoryById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update category")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @RequestBody CreateCategoryRequest request
    ) {

        ApiResponse<CategoryResponse> response =
                categoryService.updateCategory(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category")
    public ResponseEntity<ApiResponse<String>> deleteCategory(
            @PathVariable Long id
    ) {

        ApiResponse<String> response =
                categoryService.deleteCategory(id);

        return ResponseEntity.ok(response);
    }
}