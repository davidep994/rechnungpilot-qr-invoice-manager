package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public List<InvoiceDtos.InvoiceResponse> list(
            @AuthenticationPrincipal Jwt jwt) {
        return invoiceService.list(CurrentUser.companyId(jwt));
    }

    @GetMapping("/{id}")
    public InvoiceDtos.InvoiceResponse get(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return invoiceService.get(CurrentUser.companyId(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceDtos.InvoiceResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InvoiceDtos.InvoiceRequest request) {
        return invoiceService.create(CurrentUser.companyId(jwt), request);
    }

    @PutMapping("/{id}")
    public InvoiceDtos.InvoiceResponse update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody InvoiceDtos.InvoiceRequest request) {
        return invoiceService.update(CurrentUser.companyId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt,
                       @PathVariable Long id) {
        invoiceService.delete(CurrentUser.companyId(jwt), id);
    }

    @PostMapping("/{id}/send")
    public InvoiceDtos.InvoiceResponse send(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return invoiceService.send(CurrentUser.companyId(jwt), id);
    }

    @PostMapping("/{id}/pay")
    public InvoiceDtos.InvoiceResponse pay(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return invoiceService.pay(CurrentUser.companyId(jwt), id);
    }

    @PostMapping("/{id}/cancel")
    public InvoiceDtos.InvoiceResponse cancel(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return invoiceService.cancel(CurrentUser.companyId(jwt), id);
    }
}