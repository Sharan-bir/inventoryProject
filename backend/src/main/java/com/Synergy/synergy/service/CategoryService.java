package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.Category.*;
import com.Synergy.synergy.entity.Category;
import com.Synergy.synergy.exception.BadRequestException;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public ApiResponse<CategoryResponse> createCategory(CreateCategoryRequest request) {

        if (categoryRepository.existsByName(request.getName().trim())) {
            throw new BadRequestException("Category already exists");
        }

        Category category = Category.builder()
                .name(request.getName().trim())
                .build();

        Category savedCategory = categoryRepository.save(category);

        CategoryResponse response = mapToResponse(savedCategory);

        return ApiResponse.success(
                "Category created successfully",
                response,
                HttpStatus.CREATED.value()
        );
    }

    public ApiResponse<List<CategoryResponse>> getAllCategories() {

        List<CategoryResponse> categories = categoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.success(
                "Categories fetched successfully",
                categories,
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<CategoryResponse> getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        return ApiResponse.success(
                "Category fetched successfully",
                mapToResponse(category),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<CategoryResponse> updateCategory(
            Long id,
            CreateCategoryRequest request
    ) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        if (request.getName() != null) {
            category.setName(request.getName().trim());
        }

        Category updatedCategory = categoryRepository.save(category);

        return ApiResponse.success(
                "Category updated successfully",
                mapToResponse(updatedCategory),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<String> deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        categoryRepository.delete(category);

        return ApiResponse.success(
                "Category deleted successfully",
                HttpStatus.OK.value()
        );
    }

    private CategoryResponse mapToResponse(Category category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .createdAt(category.getCreatedAt())
                .build();
    }
}