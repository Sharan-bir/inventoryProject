package com.Synergy.synergy.repository;

import com.Synergy.synergy.entity.Order;
import com.Synergy.synergy.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findByOrderOrderByStatusDateAsc(Order order);
}