package com.davidepinna.rechnungpilot.invoice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceReminderRepository
        extends JpaRepository<InvoiceReminder, Long> {

    List<InvoiceReminder> findByInvoiceIdOrderByLevelAsc(Long invoiceId);

    boolean existsByInvoiceIdAndLevel(Long invoiceId, int level);
}