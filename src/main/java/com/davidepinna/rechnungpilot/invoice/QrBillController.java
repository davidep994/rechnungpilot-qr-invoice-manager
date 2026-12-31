package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invoices")
public class QrBillController {

    private final QrBillService qrBillService;

    public QrBillController(QrBillService qrBillService) {
        this.qrBillService = qrBillService;
    }

    @GetMapping("/{id}/qr-bill")
    public QrBillService.QrBillResponse qrBill(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return qrBillService.qrBill(CurrentUser.companyId(jwt), id);
    }

    @GetMapping(value = "/{id}/qr-code.png", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrCode(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(qrBillService.qrCodePng(CurrentUser.companyId(jwt), id));
    }
}