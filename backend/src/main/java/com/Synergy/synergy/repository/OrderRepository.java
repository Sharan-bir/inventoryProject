package com.Synergy.synergy.repository;

import com.Synergy.synergy.entity.Order;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByOrderId(String orderId);

    Page<Order> findByUser(
            User user,
            Pageable pageable
    );

    Page<Order> findByUserAndOrderIdContainingIgnoreCaseOrUserAndCustomerFirstNameContainingIgnoreCase(
            User user1,
            String orderId,
            User user2,
            String customerName,
            Pageable pageable
    );

    Long countByUser(User user);

    Long countByUserAndStatus(
            User user,
            OrderStatus status
    );

    @Query("""
            SELECT COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.user = :user
            AND o.status = 'DELIVERED'
            """)
    BigDecimal getTotalRevenue(
            @Param("user") User user
    );

    @Query("""
            SELECT DATE(o.createdAt), COUNT(o)
            FROM Order o
            WHERE o.user = :user
            AND o.createdAt >= :startDate
            GROUP BY DATE(o.createdAt)
            ORDER BY DATE(o.createdAt)
            """)
    List<Object[]> getOrdersByDate(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate
    );

    @Query("""
            SELECT CAST(FUNCTION('TO_CHAR', o.createdAt, 'YYYY-MM') AS string),
                   COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.user = :user
            AND o.status = 'DELIVERED'
            AND o.createdAt >= :startDate
            GROUP BY FUNCTION('TO_CHAR', o.createdAt, 'YYYY-MM')
            ORDER BY FUNCTION('TO_CHAR', o.createdAt, 'YYYY-MM')
            """)
    List<Object[]> getRevenueByMonth(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate
    );

    @Query("""
            SELECT CAST(DATE(o.createdAt) AS string),
                   COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.user = :user
            AND o.status = 'DELIVERED'
            AND o.createdAt >= :startDate
            GROUP BY DATE(o.createdAt)
            ORDER BY DATE(o.createdAt)
            """)
    List<Object[]> getRevenueByDate(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate
    );

    @Query("""
            SELECT p.name, COALESCE(SUM(oi.quantity), 0)
            FROM OrderItem oi
            JOIN oi.order o
            JOIN oi.product p
            WHERE o.user = :user
            AND o.status = 'DELIVERED'
            AND o.createdAt >= :startDate
            GROUP BY p.id, p.name
            ORDER BY SUM(oi.quantity) DESC
            """)
    List<Object[]> findTopSellingProducts(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate
    );
}