package com.davidepinna.rechnungpilot.invoice;

import com.davidepinna.rechnungpilot.common.ApiException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DueDateService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceReminderRepository reminderRepository;

    public DueDateService(InvoiceRepository invoiceRepository,
                          InvoiceReminderRepository reminderRepository) {
        this.invoiceRepository = invoiceRepository;
        this.reminderRepository = reminderRepository;
    }

    public record ReminderResponse(Long id, Long invoiceId, int level,
                                   BigDecimal fee, String createdAt) {
        public static ReminderResponse from(InvoiceReminder reminder) {
            return new ReminderResponse(
                    reminder.getId(),
                    reminder.getInvoice().getId(),
                    reminder.getLevel(),
                    reminder.getFee(),
                    reminder.getCreatedAt().toString());
        }
    }

    public record DashboardResponse(
            long draftCount, long sentCount, long overdueCount, long paidCount,
            BigDecimal openAmount, BigDecimal overdueAmount,
            BigDecimal paidThisMonth, BigDecimal paidThisYear) {
    }

    @Scheduled(cron = "0 15 6 * * *", zone = "Europe/Zurich")
    @Transactional
    public void scheduledOverdueCheck() {
        markOverdueInvoices(LocalDate.now());
    }

    @Transactional
    public int markOverdueInvoices(LocalDate today) {
        List<Invoice> due = invoiceRepository
                .findByStatusAndDueDateBefore(InvoiceStatus.SENT, today);
        due.forEach(Invoice::markOverdue);
        return due.size();
    }

    @Transactional
    public ReminderResponse createReminder(Long companyId, Long invoiceId) {
        Invoice invoice = invoiceRepository
                .findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
        if (invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw ApiException.conflict("INVOICE_NOT_OVERDUE",
                    "Reminders can only be created for overdue invoices");
        }
        long daysOverdue = ChronoUnit.DAYS.between(
                invoice.getDueDate(), LocalDate.now());
        int level = daysOverdue >= 30 ? 3 : daysOverdue >= 14 ? 2 : 1;
        if (reminderRepository.existsByInvoiceIdAndLevel(invoiceId, level)) {
            throw ApiException.conflict("REMINDER_ALREADY_EXISTS",
                    "Reminder level " + level + " already exists");
        }
        BigDecimal fee = switch (level) {
            case 1 -> BigDecimal.ZERO;
            case 2 -> new BigDecimal("10.00");
            default -> new BigDecimal("20.00");
        };
        return ReminderResponse.from(reminderRepository.save(
                new InvoiceReminder(invoice, level, fee)));
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> reminders(Long companyId, Long invoiceId) {
        invoiceRepository.findByIdAndCompanyId(invoiceId, companyId)
                .orElseThrow(() -> ApiException.notFound(
                        "INVOICE_NOT_FOUND", "Invoice not found"));
        return reminderRepository.findByInvoiceIdOrderByLevelAsc(invoiceId)
                .stream().map(ReminderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(Long companyId) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate yearStart = today.withDayOfYear(1);
        return new DashboardResponse(
                invoiceRepository.countByCompanyIdAndStatus(
                        companyId, InvoiceStatus.DRAFT),
                invoiceRepository.countByCompanyIdAndStatus(
                        companyId, InvoiceStatus.SENT),
                invoiceRepository.countByCompanyIdAndStatus(
                        companyId, InvoiceStatus.OVERDUE),
                invoiceRepository.countByCompanyIdAndStatus(
                        companyId, InvoiceStatus.PAID),
                invoiceRepository.sumTotalByCompanyAndStatuses(companyId,
                        List.of(InvoiceStatus.SENT, InvoiceStatus.OVERDUE)),
                invoiceRepository.sumTotalByCompanyAndStatuses(companyId,
                        List.of(InvoiceStatus.OVERDUE)),
                invoiceRepository.sumTotalByCompanyStatusAndPeriod(companyId,
                        InvoiceStatus.PAID, monthStart, monthStart.plusMonths(1)),
                invoiceRepository.sumTotalByCompanyStatusAndPeriod(companyId,
                        InvoiceStatus.PAID, yearStart, yearStart.plusYears(1)));
    }
}