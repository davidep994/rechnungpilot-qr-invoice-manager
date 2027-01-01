package com.davidepinna.rechnungpilot.payment;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public record PaymentRequest(
            @NotNull @Positive BigDecimal amount,
            LocalDate paymentDate) {
    }

    @PostMapping("/invoices/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentService.BalanceResponse addPayment(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request) {
        return paymentService.addManualPayment(
                CurrentUser.companyId(jwt), id,
                request.amount(), request.paymentDate());
    }

    @GetMapping("/invoices/{id}/payments")
    public List<PaymentService.PaymentResponse> payments(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return paymentService.payments(CurrentUser.companyId(jwt), id);
    }

    @GetMapping("/invoices/{id}/balance")
    public PaymentService.BalanceResponse balance(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return paymentService.balance(CurrentUser.companyId(jwt), id);
    }

    @GetMapping("/payments/unmatched")
    public List<PaymentService.PaymentResponse> unmatched(
            @AuthenticationPrincipal Jwt jwt) {
        return paymentService.unmatched(CurrentUser.companyId(jwt));
    }

    @PostMapping(value = "/payments/camt054",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PaymentService.ImportResponse importCamt054(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("file") MultipartFile file) throws IOException {
        return paymentService.importCamt054(
                CurrentUser.companyId(jwt), file.getBytes());
    }
}