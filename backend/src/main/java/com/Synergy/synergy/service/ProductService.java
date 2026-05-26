package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.ProductDTO.*;
import com.Synergy.synergy.entity.Category;
import com.Synergy.synergy.entity.Product;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.CategoryRepository;
import com.Synergy.synergy.repository.ProductRepository;
import com.Synergy.synergy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    public ApiResponse<ProductResponse> createProduct(
            CreateProductRequest request
    ) {

        User currentUser = getCurrentUser();

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        Product product = Product.builder()
                .name(request.getName())
                .category(category)
                .user(currentUser)
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();

        Product savedProduct = productRepository.save(product);

        return ApiResponse.success(
                "Product created successfully",
                mapToResponse(savedProduct),
                HttpStatus.CREATED.value()
        );
    }

    public ApiResponse<Page<ProductResponse>> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction,
            String search,
            Long categoryId
    ) {

        User currentUser = getCurrentUser();

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasCategory = categoryId != null;

        if (hasSearch && hasCategory) {

            productPage =
                    productRepository
                            .findByUserAndCategoryIdAndNameContainingIgnoreCase(
                                    currentUser,
                                    categoryId,
                                    search,
                                    pageable
                            );

        } else if (hasSearch) {

            productPage =
                    productRepository
                            .findByUserAndNameContainingIgnoreCase(
                                    currentUser,
                                    search,
                                    pageable
                            );

        } else if (hasCategory) {

            productPage =
                    productRepository
                            .findByUserAndCategoryId(
                                    currentUser,
                                    categoryId,
                                    pageable
                            );

        } else {

            productPage =
                    productRepository
                            .findByUser(
                                    currentUser,
                                    pageable
                            );
        }

        Page<ProductResponse> response =
                productPage.map(this::mapToResponse);

        return ApiResponse.success(
                "Products fetched successfully",
                response,
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<Integer> bulkUpdateInventory(BulkInventoryUpdateRequest request) {
        User currentUser = getCurrentUser();
        int updated = 0;
        for (BulkInventoryUpdateRequest.ProductUpdate pu : request.getProducts()) {
            Product product = productRepository.findById(pu.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + pu.getProductId()));
            if (!product.getUser().getId().equals(currentUser.getId())) {
                throw new ResourceNotFoundException("Product not found with id: " + pu.getProductId());
            }
            product.setQuantity(pu.getQuantity());
            productRepository.save(product);
            updated++;
        }
        return ApiResponse.success(updated + " products updated successfully", updated, HttpStatus.OK.value());
    }

    public ApiResponse<ProductResponse> getProductById(Long id) {

        User currentUser = getCurrentUser();

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (!product.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Product not found");
        }

        return ApiResponse.success(
                "Product fetched successfully",
                mapToResponse(product),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<ProductResponse> updateProduct(
            Long id,
            UpdateProductRequest request
    ) {

        User currentUser = getCurrentUser();

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (!product.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Product not found");
        }

        if (request.getName() != null) {
            product.setName(request.getName());
        }

        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }

        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }

        if (request.getQuantity() != null) {
            product.setQuantity(request.getQuantity());
        }

        if (request.getCategoryId() != null) {

            Category category =
                    categoryRepository.findById(request.getCategoryId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Category not found"));

            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);

        return ApiResponse.success(
                "Product updated successfully",
                mapToResponse(updatedProduct),
                HttpStatus.OK.value()
        );
    }

    public ApiResponse<Page<ProductResponse>> getLowStockProducts(int page, int size, int threshold) {
        User currentUser = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("quantity").ascending());
        Page<Product> productPage = productRepository.findByUserAndQuantityLessThan(currentUser, threshold, pageable);
        Page<ProductResponse> response = productPage.map(this::mapToResponse);
        return ApiResponse.success("Low stock products fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<String> deleteProduct(Long id) {

        User currentUser = getCurrentUser();

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (!product.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Product not found");
        }

        productRepository.delete(product);

        return ApiResponse.success(
                "Product deleted successfully",
                HttpStatus.OK.value()
        );
    }

    private ProductResponse mapToResponse(Product product) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .userId(product.getUser().getId())
                .userEmail(product.getUser().getEmail())
                .createdAt(product.getCreatedAt())
                .build();
    }
}