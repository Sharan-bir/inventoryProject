package com.Synergy.synergy.controller;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.invoice.InvoiceResponse;
import com.Synergy.synergy.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Invoice", description = "Invoice APIs")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/invoices")
    @Operation(summary = "Get all invoices with pagination")
    public ResponseEntity<ApiResponse<Page<InvoiceResponse>>> getAllInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "invoiceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(invoiceService.getAllInvoices(page, size, sortBy, direction, search));
    }

    @PostMapping("/orders/{orderId}/invoice")
    @Operation(summary = "Generate invoice for order")
    public ResponseEntity<ApiResponse<InvoiceResponse>> generateInvoice(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(invoiceService.generateInvoice(orderId));
    }

    @GetMapping("/orders/{orderId}/invoice")
    @Operation(summary = "Get invoice by order id")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoice(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(invoiceService.getInvoiceByOrderId(orderId));
    }

    @GetMapping("/orders/{orderId}/invoice/download")
    @Operation(summary = "Download invoice PDF")
    public ResponseEntity<Resource> downloadInvoice(
            @PathVariable Long orderId
    ) {
        Resource resource = invoiceService.downloadInvoice(orderId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"invoice-" + orderId + ".pdf\"")
                .body(resource);
    }
}
