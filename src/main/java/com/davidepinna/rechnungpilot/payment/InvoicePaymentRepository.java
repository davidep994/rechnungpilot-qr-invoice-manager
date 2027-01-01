package com.davidepinna.rechnungpilot.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface InvoicePaymentRepository
        extends JpaRepository<InvoicePayment, Long> {

    List<InvoicePayment> findByInvoiceIdOrderByPaymentDateAscIdAsc(
            Long invoiceId);

    List<InvoicePayment> findByCompanyIdAndInvoiceIsNullOrderByPaymentDateAsc(
            Long companyId);

    boolean existsByCompanyIdAndBankReference(
            Long companyId, String bankReference);

    @Query("""
            select coalesce(sum(p.amount), 0) from InvoicePayment p
            where p.invoice.id = :invoiceId
            """)
    BigDecimal sumByInvoiceId(@Param("invoiceId") Long invoiceId);
}