package com.davidepinna.rechnungpilot.integration;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/imports")
public class ExtractaImportController {
    private final ExtractaImportService service;
    public ExtractaImportController(ExtractaImportService service) { this.service = service; }

    @PostMapping("/extracta")
    public ResponseEntity<ExtractaImportDtos.Response> importExtracta(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ExtractaImportDtos.Request request) {
        var response = service.importInvoice(CurrentUser.companyId(jwt), request);
        return ResponseEntity.status(response.replayed() ? HttpStatus.OK : HttpStatus.CREATED).body(response);
    }
}
