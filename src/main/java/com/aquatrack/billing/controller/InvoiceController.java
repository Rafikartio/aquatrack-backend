package com.aquatrack.billing.controller;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.billing.dto.request.GenerateInvoiceRequest;
import com.aquatrack.billing.dto.response.BillingWindowResponse;
import com.aquatrack.billing.dto.response.InvoiceDetails;
import com.aquatrack.billing.dto.response.InvoiceSummary;
import com.aquatrack.billing.service.InvoicePdfService;
import com.aquatrack.billing.service.InvoiceService;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.InvoiceStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<InvoiceDetails> generateInvoice(@Valid @RequestBody GenerateInvoiceRequest request) {
        log.info("Received request to generate an invoice");
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.generateInvoice(request));
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<Void> markInvoicePaid(@PathVariable Long id) {
        log.info("Received request to mark invoice {} paid", id);
        invoiceService.markInvoicePaid(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PageResponse<InvoiceSummary>> myInvoices(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.getCustomerInvoices(status, pageable));
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<InvoiceDetails> myInvoiceDetails(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getCustomerInvoiceDetails(id));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<InvoiceSummary>> ownerInvoices(
            @PageableDefault Pageable pageable,
            @RequestParam Long plantId,
            @RequestParam(required = false) Long subscriptionId,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) String customerName) {
        return ResponseEntity.ok(invoiceService.getOwnerInvoices(plantId, subscriptionId, status, customerName, pageable));
    }

    @GetMapping("/owner/{id}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<InvoiceDetails> ownerInvoiceDetails(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getOwnerInvoiceDetails(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<InvoiceSummary>> adminInvoices(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) String plantName,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.getAdminInvoices(plantName, customerName, status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceDetails> adminInvoiceDetails(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getAdminInvoiceDetails(id));
    }

    @GetMapping("/me/{id}/pdf")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<byte[]> downloadCustomerInvoicePdf(@PathVariable Long id) {
        Long customerId = currentUserProvider.getCurrentUserId();
        InvoiceDetails invoice = invoiceService.getCustomerInvoiceDetails(id);

        byte[] pdfContent = invoicePdfService.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=\"" + invoice.invoiceNumber() + ".pdf\"")
                .body(pdfContent);
    }

    @GetMapping("/owner/{id}/pdf")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<byte[]> downloadOwnerInvoicePdf(@PathVariable Long id) {
        InvoiceDetails invoice = invoiceService.getOwnerInvoiceDetails(id);

        byte[] pdfContent = invoicePdfService.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=\"" + invoice.invoiceNumber() + ".pdf\"")
                .body(pdfContent);
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadAdminInvoicePdf(@PathVariable Long id) {
        InvoiceDetails invoice = invoiceService.getAdminInvoiceDetails(id);

        byte[] pdfContent = invoicePdfService.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=\"" + invoice.invoiceNumber() + ".pdf\"")
                .body(pdfContent);
    }

    @GetMapping("/owner/billing-window")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<BillingWindowResponse> billingWindow(@RequestParam Long subscriptionId) {
        return ResponseEntity.ok(invoiceService.getBillingWindow(subscriptionId));
    }
}