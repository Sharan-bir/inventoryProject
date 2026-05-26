package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.invoice.InvoiceResponse;
import com.Synergy.synergy.entity.Invoice;
import com.Synergy.synergy.entity.Order;
import com.Synergy.synergy.entity.OrderItem;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.InvoiceRepository;
import com.Synergy.synergy.repository.OrderRepository;
import com.Synergy.synergy.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Value("${app.invoice.storage-path:invoices}")
    private String invoiceStoragePath;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public ApiResponse<InvoiceResponse> generateInvoice(Long orderId) {
        User currentUser = getCurrentUser();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }

        if (invoiceRepository.findByOrderId(orderId).isPresent()) {
            Invoice existing = invoiceRepository.findByOrderId(orderId).get();
            return ApiResponse.success("Invoice already exists", mapToResponse(existing), HttpStatus.OK.value());
        }

        String invoiceNumber = generateInvoiceNumber();

        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setInvoiceDate(LocalDateTime.now());
        invoice.setTotalAmount(order.getTotalPrice());

        String pdfPath = generatePdf(order, invoiceNumber);
        invoice.setPdfPath(pdfPath);

        Invoice saved = invoiceRepository.save(invoice);

        return ApiResponse.success("Invoice generated successfully", mapToResponse(saved), HttpStatus.CREATED.value());
    }

    public ApiResponse<InvoiceResponse> getInvoiceByOrderId(Long orderId) {
        getCurrentUser();

        Invoice invoice = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for this order"));

        return ApiResponse.success("Invoice fetched successfully", mapToResponse(invoice), HttpStatus.OK.value());
    }

    public ApiResponse<Page<InvoiceResponse>> getAllInvoices(int page, int size, String sortBy, String direction, String search) {
        User currentUser = getCurrentUser();
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Invoice> invoicePage;
        if (search != null && !search.isBlank()) {
            invoicePage = invoiceRepository.findByOrderUserAndOrderCustomerFirstNameContainingIgnoreCaseOrOrderCustomerLastNameContainingIgnoreCase(
                    currentUser, search, search, pageable);
        } else {
            invoicePage = invoiceRepository.findByOrderUser(currentUser, pageable);
        }

        Page<InvoiceResponse> response = invoicePage.map(this::mapToResponse);
        return ApiResponse.success("Invoices fetched successfully", response, HttpStatus.OK.value());
    }

    public Resource downloadInvoice(Long orderId) {
        getCurrentUser();

        Invoice invoice = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for this order"));

        File file = new File(invoice.getPdfPath());
        if (!file.exists()) {
            throw new ResourceNotFoundException("Invoice PDF file not found");
        }

        return new FileSystemResource(file);
    }

    private String generatePdf(Order order, String invoiceNumber) {
        File dir = new File(invoiceStoragePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filename = invoiceNumber.replace("#", "INV") + ".pdf";
        String filepath = invoiceStoragePath + File.separator + filename;

        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(filepath));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new Color(33, 37, 41));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(73, 80, 87));
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(33, 37, 41));
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(108, 117, 125));

            Paragraph title = new Paragraph("INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            Paragraph invoiceNum = new Paragraph("Invoice #: " + invoiceNumber, headerFont);
            invoiceNum.setSpacingAfter(5);
            document.add(invoiceNum);

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            Paragraph date = new Paragraph("Date: " + LocalDateTime.now().format(dtf), normalFont);
            date.setSpacingAfter(5);
            document.add(date);

            Paragraph orderId = new Paragraph("Order #: " + order.getOrderId(), normalFont);
            orderId.setSpacingAfter(5);
            document.add(orderId);

            Paragraph customer = new Paragraph("Customer: " + order.getCustomer().getFirstName() + " " +
                    (order.getCustomer().getLastName() != null ? order.getCustomer().getLastName() : ""), normalFont);
            customer.setSpacingAfter(20);
            document.add(customer);

            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);

            float[] widths = {40f, 20f, 20f, 20f};
            table.setWidths(widths);

            table.addCell(createPdfCell("Product", headerFont, Color.LIGHT_GRAY));
            table.addCell(createPdfCell("Price", headerFont, Color.LIGHT_GRAY));
            table.addCell(createPdfCell("Qty", headerFont, Color.LIGHT_GRAY));
            table.addCell(createPdfCell("Subtotal", headerFont, Color.LIGHT_GRAY));

            for (OrderItem item : order.getOrderItems()) {
                table.addCell(createPdfCell(item.getProduct().getName(), normalFont, Color.WHITE));
                table.addCell(createPdfCell("$" + item.getPrice().toString(), normalFont, Color.WHITE));
                table.addCell(createPdfCell(item.getQuantity().toString(), normalFont, Color.WHITE));
                table.addCell(createPdfCell("$" + item.getSubTotal().toString(), normalFont, Color.WHITE));
            }

            document.add(table);

            document.add(new Paragraph(" "));

            Paragraph total = new Paragraph("Total Amount: $" + order.getTotalPrice().toString(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(0, 123, 255)));
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingAfter(30);
            document.add(total);

            Paragraph address = new Paragraph("Delivery Address: " +
                    (order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "N/A"), smallFont);
            address.setSpacingAfter(5);
            document.add(address);

            if (order.getDeliveryDate() != null) {
                Paragraph deliveryDate = new Paragraph("Delivery Date: " + order.getDeliveryDate().format(dtf), smallFont);
                deliveryDate.setSpacingAfter(5);
                document.add(deliveryDate);
            }

            Paragraph status = new Paragraph("Status: " + order.getStatus().name(), smallFont);
            status.setSpacingAfter(20);
            document.add(status);

            Paragraph footer = new Paragraph("Thank you for your business!", headerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            document.add(footer);

            document.close();

            return new File(filepath).getAbsolutePath();
        } catch (DocumentException | IOException e) {
            throw new RuntimeException("Failed to generate PDF invoice", e);
        }
    }

    private PdfPCell createPdfCell(String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(8);
        return cell;
    }

    private String generateInvoiceNumber() {
        Random random = new Random();
        String invoiceNum;
        do {
            int number = 100000 + random.nextInt(900000);
            invoiceNum = "#INV" + number;
        } while (invoiceRepository.existsByInvoiceNumber(invoiceNum));
        return invoiceNum;
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .orderId(invoice.getOrder().getId())
                .orderNumber(invoice.getOrder().getOrderId())
                .customerName(invoice.getOrder().getCustomer().getFirstName()
                        + " " + (invoice.getOrder().getCustomer().getLastName() != null ? invoice.getOrder().getCustomer().getLastName() : ""))
                .invoiceNumber(invoice.getInvoiceNumber())
                .invoiceDate(invoice.getInvoiceDate())
                .totalAmount(invoice.getTotalAmount())
                .createdAt(invoice.getCreatedAt())
                .build();
    }
}
