package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DueDateService dueDateService;

    public DashboardController(DueDateService dueDateService) {
        this.dueDateService = dueDateService;
    }

    @GetMapping("/dashboard")
    public DueDateService.DashboardResponse dashboard(
            @AuthenticationPrincipal Jwt jwt) {
        return dueDateService.dashboard(CurrentUser.companyId(jwt));
    }

    @PostMapping("/dashboard/overdue-check")
    public Map<String, Integer> overdueCheck(
            @AuthenticationPrincipal Jwt jwt) {
        return Map.of("markedOverdue",
                dueDateService.markOverdueInvoices(LocalDate.now()));
    }

    @PostMapping("/invoices/{id}/reminders")
    @ResponseStatus(HttpStatus.CREATED)
    public DueDateService.ReminderResponse createReminder(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return dueDateService.createReminder(CurrentUser.companyId(jwt), id);
    }

    @GetMapping("/invoices/{id}/reminders")
    public List<DueDateService.ReminderResponse> reminders(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return dueDateService.reminders(CurrentUser.companyId(jwt), id);
    }
}