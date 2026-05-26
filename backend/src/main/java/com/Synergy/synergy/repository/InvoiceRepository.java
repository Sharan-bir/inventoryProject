package com.Synergy.synergy.repository;

import com.Synergy.synergy.entity.Invoice;
import com.Synergy.synergy.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByOrderId(Long orderId);
    boolean existsByInvoiceNumber(String invoiceNumber);
    Page<Invoice> findByOrderUser(User user, Pageable pageable);
    Page<Invoice> findByOrderUserAndOrderCustomerFirstNameContainingIgnoreCaseOrOrderCustomerLastNameContainingIgnoreCase(
            User user, String firstName, String lastName, Pageable pageable);
}
