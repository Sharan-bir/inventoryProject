package com.Synergy.synergy.repository;

import com.Synergy.synergy.entity.Product;
import com.Synergy.synergy.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByUser(
            User user,
            Pageable pageable
    );

    Page<Product> findByUserAndNameContainingIgnoreCase(
            User user,
            String name,
            Pageable pageable
    );

    Page<Product> findByUserAndCategoryId(
            User user,
            Long categoryId,
            Pageable pageable
    );

    Page<Product> findByUserAndCategoryIdAndNameContainingIgnoreCase(
            User user,
            Long categoryId,
            String name,
            Pageable pageable
    );

    Page<Product> findByUserAndQuantityLessThan(
            User user,
            Integer threshold,
            Pageable pageable
    );

    Long countByUserAndQuantityLessThan(
            User user,
            Integer threshold
    );
}