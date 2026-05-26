package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.dashboard.*;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.entity.enums.OrderStatus;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.CustomerRepository;
import com.Synergy.synergy.repository.OrderRepository;
import com.Synergy.synergy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public ApiResponse<DashboardSummaryResponse> getDashboardSummary() {
        User currentUser = getCurrentUser();
        BigDecimal totalRevenue = orderRepository.getTotalRevenue(currentUser);
        Long totalOrders = orderRepository.countByUser(currentUser);
        Long totalCustomers = customerRepository.countByUserAndIsActiveTrue(currentUser);
        DashboardSummaryResponse response = DashboardSummaryResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .totalCustomers(totalCustomers)
                .build();
        return ApiResponse.success("Dashboard summary fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<List<OrdersByDateResponse>> getOrdersByDate(int days) {
        User currentUser = getCurrentUser();
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Object[]> results = orderRepository.getOrdersByDate(currentUser, startDate);
        List<OrdersByDateResponse> response = results.stream()
                .map(row -> new OrdersByDateResponse(row[0].toString(), ((Number) row[1]).longValue()))
                .toList();
        return ApiResponse.success("Orders by date fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<List<OrderStatusCountResponse>> getOrdersByStatus() {
        User currentUser = getCurrentUser();
        List<OrderStatusCountResponse> response = new ArrayList<>();
        response.add(new OrderStatusCountResponse(OrderStatus.PLACED, orderRepository.countByUserAndStatus(currentUser, OrderStatus.PLACED)));
        response.add(new OrderStatusCountResponse(OrderStatus.PROCESSING, orderRepository.countByUserAndStatus(currentUser, OrderStatus.PROCESSING)));
        response.add(new OrderStatusCountResponse(OrderStatus.SHIPPED, orderRepository.countByUserAndStatus(currentUser, OrderStatus.SHIPPED)));
        response.add(new OrderStatusCountResponse(OrderStatus.DELIVERED, orderRepository.countByUserAndStatus(currentUser, OrderStatus.DELIVERED)));
        response.add(new OrderStatusCountResponse(OrderStatus.CANCELLED, orderRepository.countByUserAndStatus(currentUser, OrderStatus.CANCELLED)));
        return ApiResponse.success("Order status analytics fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<List<RevenueByMonthResponse>> getRevenueByMonth(int months) {
        User currentUser = getCurrentUser();
        LocalDateTime startDate = LocalDateTime.now().minusMonths(months);
        List<Object[]> results = orderRepository.getRevenueByMonth(currentUser, startDate);
        List<RevenueByMonthResponse> response = results.stream()
                .map(row -> new RevenueByMonthResponse(row[0].toString(), (BigDecimal) row[1]))
                .toList();
        return ApiResponse.success("Revenue analytics fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<List<RevenueByDateResponse>> getRevenueByDate(int days) {
        User currentUser = getCurrentUser();
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Object[]> results = orderRepository.getRevenueByDate(currentUser, startDate);
        List<RevenueByDateResponse> response = results.stream()
                .map(row -> new RevenueByDateResponse(row[0].toString(), (BigDecimal) row[1]))
                .toList();
        return ApiResponse.success("Revenue by date fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<List<TopProductResponse>> getTopProducts(int months) {
        User currentUser = getCurrentUser();
        LocalDateTime startDate = LocalDateTime.now().minusMonths(months);
        List<Object[]> results = orderRepository.findTopSellingProducts(currentUser, startDate);
        List<TopProductResponse> response = results.stream()
                .limit(5)
                .map(row -> new TopProductResponse(row[0].toString(), ((Number) row[1]).longValue()))
                .toList();
        return ApiResponse.success("Top products fetched successfully", response, HttpStatus.OK.value());
    }
}
