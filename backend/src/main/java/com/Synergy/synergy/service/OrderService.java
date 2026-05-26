package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.order.*;
import com.Synergy.synergy.entity.*;
import com.Synergy.synergy.entity.enums.OrderStatus;
import com.Synergy.synergy.entity.enums.PaymentStatus;
import com.Synergy.synergy.exception.BadRequestException;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final InvoiceService invoiceService;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public ApiResponse<List<OrderStatusHistoryResponse>> getOrderHistory(Long orderId) {
        User currentUser = getCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }
        List<OrderStatusHistory> history =
                orderStatusHistoryRepository.findByOrderOrderByStatusDateAsc(order);
        List<OrderStatusHistoryResponse> response = history.stream()
                .map(item -> OrderStatusHistoryResponse.builder()
                        .status(item.getStatus())
                        .statusDate(item.getStatusDate())
                        .build())
                .toList();
        return ApiResponse.success("Order history fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<OrderResponse> createOrder(CreateOrderRequest request) {
        User currentUser = getCurrentUser();
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (!customer.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Customer not found");
        }

        Order order = new Order();
        order.setOrderId(generateOrderId());
        order.setCustomer(customer);
        order.setUser(currentUser);
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentStatus(PaymentStatus.UNPAID);

        // Use customer's address if checkbox is ticked or delivery address is empty
        if (Boolean.TRUE.equals(request.getUseCustomerAddress()) || (request.getDeliveryAddress() == null || request.getDeliveryAddress().isBlank())) {
            StringBuilder addr = new StringBuilder();
            if (customer.getAddress() != null) addr.append(customer.getAddress());
            if (customer.getCity() != null) {
                if (!addr.isEmpty()) addr.append(", ");
                addr.append(customer.getCity());
            }
            if (customer.getCountry() != null) {
                if (!addr.isEmpty()) addr.append(", ");
                addr.append(customer.getCountry());
            }
            order.setDeliveryAddress(addr.length() > 0 ? addr.toString() : null);
        } else {
            order.setDeliveryAddress(request.getDeliveryAddress());
        }

        if (request.getDeliveryDate() != null && !request.getDeliveryDate().isBlank()) {
            try {
                LocalDate date = LocalDate.parse(request.getDeliveryDate(), DateTimeFormatter.ISO_DATE);
                if (date.isBefore(LocalDate.now())) {
                    throw new BadRequestException("Delivery date cannot be in the past");
                }
                order.setDeliveryDate(date.atStartOfDay());
                order.setPaymentDueDate(date.atStartOfDay().plusDays(7));
            } catch (BadRequestException e) {
                throw e;
            } catch (DateTimeParseException e) {
                throw new BadRequestException("Invalid delivery date format. Use yyyy-MM-dd");
            }
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for (CreateOrderItemRequest itemRequest : request.getProducts()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            if (!product.getUser().getId().equals(currentUser.getId())) {
                throw new ResourceNotFoundException("Product not found");
            }
            if (product.getQuantity() < itemRequest.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }
            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalPrice = totalPrice.add(subTotal);
            product.setQuantity(product.getQuantity() - itemRequest.getQuantity());
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .price(product.getPrice())
                    .subTotal(subTotal)
                    .build();
            order.getOrderItems().add(orderItem);
        }

        order.setTotalPrice(totalPrice);

        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .status(OrderStatus.PLACED)
                .build();
        order.getStatusHistory().add(history);

        Order savedOrder = orderRepository.save(order);
        return ApiResponse.success("Order created successfully", mapToResponse(savedOrder), HttpStatus.CREATED.value());
    }

    public ApiResponse<Page<OrderResponse>> getAllOrders(int page, int size, String sortBy, String direction, String search) {
        User currentUser = getCurrentUser();
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Order> orderPage;
        if (search != null && !search.isBlank()) {
            orderPage = orderRepository
                    .findByUserAndOrderIdContainingIgnoreCaseOrUserAndCustomerFirstNameContainingIgnoreCase(
                            currentUser, search, currentUser, search, pageable);
        } else {
            orderPage = orderRepository.findByUser(currentUser, pageable);
        }
        Page<OrderResponse> response = orderPage.map(this::mapToResponse);
        return ApiResponse.success("Orders fetched successfully", response, HttpStatus.OK.value());
    }

    public ApiResponse<OrderResponse> getOrderById(Long id) {
        User currentUser = getCurrentUser();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }
        return ApiResponse.success("Order fetched successfully", mapToResponse(order), HttpStatus.OK.value());
    }

    public ApiResponse<OrderResponse> updateOrder(Long id, UpdateOrderRequest request) {
        User currentUser = getCurrentUser();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }

        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot update a " + order.getStatus().name() + " order");
        }

        if (request.getDeliveryAddress() != null) {
            order.setDeliveryAddress(request.getDeliveryAddress());
        }

        if (request.getDeliveryDate() != null && !request.getDeliveryDate().isBlank()) {
            try {
                LocalDate date = LocalDate.parse(request.getDeliveryDate(), DateTimeFormatter.ISO_DATE);
                if (date.isBefore(LocalDate.now())) {
                    throw new BadRequestException("Delivery date cannot be in the past");
                }
                order.setDeliveryDate(date.atStartOfDay());
            } catch (BadRequestException e) {
                throw e;
            } catch (DateTimeParseException e) {
                throw new BadRequestException("Invalid delivery date format. Use yyyy-MM-dd");
            }
        }

        if (request.getPaymentDueDate() != null && !request.getPaymentDueDate().isBlank()) {
            try {
                LocalDate date = LocalDate.parse(request.getPaymentDueDate(), DateTimeFormatter.ISO_DATE);
                order.setPaymentDueDate(date.atStartOfDay());
            } catch (DateTimeParseException e) {
                throw new BadRequestException("Invalid payment due date format. Use yyyy-MM-dd");
            }
        }

        if (request.getPaymentStatus() != null && !request.getPaymentStatus().isBlank()) {
            try {
                order.setPaymentStatus(PaymentStatus.valueOf(request.getPaymentStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid payment status. Use PAID or UNPAID");
            }
        }

        if (request.getStatus() != null) {
            if (order.getStatus() == request.getStatus()) {
                throw new BadRequestException("Order is already in " + request.getStatus().name() + " status");
            }
            order.setStatus(request.getStatus());

            if (request.getStatus() == OrderStatus.DELIVERED) {
                LocalDateTime dueDate = order.getDeliveryDate() != null
                        ? order.getDeliveryDate().plusDays(7)
                        : LocalDateTime.now().plusDays(7);
                order.setPaymentDueDate(dueDate);
            }

            OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                    .order(order)
                    .status(request.getStatus())
                    .build();
            order.getStatusHistory().add(statusHistory);
        }

        if (request.getStatus() == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                product.setQuantity(product.getQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }

        Order updatedOrder = orderRepository.save(order);

        if (request.getStatus() == OrderStatus.DELIVERED) {
            try {
                invoiceService.generateInvoice(order.getId());
            } catch (Exception e) {
                System.err.println("Failed to auto-generate invoice: " + e.getMessage());
            }
        }

        return ApiResponse.success("Order updated successfully", mapToResponse(updatedOrder), HttpStatus.OK.value());
    }

    private String generateOrderId() {
        Random random = new Random();
        String orderId;
        do {
            int number = 100000 + random.nextInt(900000);
            orderId = "#ORD" + number;
        } while (orderRepository.existsByOrderId(orderId));
        return orderId;
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getOrderItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subTotal(item.getSubTotal())
                        .build())
                .toList();

        List<OrderStatusHistoryResponse> history = order.getStatusHistory().stream()
                .map(status -> OrderStatusHistoryResponse.builder()
                        .status(status.getStatus())
                        .statusDate(status.getStatusDate())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .orderId(order.getOrderId())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName())
                .totalPrice(order.getTotalPrice())
                .deliveryAddress(order.getDeliveryAddress())
                .status(order.getStatus())
                .deliveryDate(order.getDeliveryDate())
                .paymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().name() : "UNPAID")
                .paymentDueDate(order.getPaymentDueDate())
                .createdAt(order.getCreatedAt())
                .items(items)
                .statusHistory(history)
                .build();
    }
}
