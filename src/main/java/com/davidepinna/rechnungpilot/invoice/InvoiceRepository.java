package com.davidepinna.rechnungpilot.invoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByCompanyIdOrderByIssueDateDescIdDesc(Long companyId);

    Optional<Invoice> findByIdAndCompanyId(Long id, Long companyId);

    Optional<Invoice> findByCompanyIdAndExternalSourceAndExternalDocumentId(
            Long companyId, String externalSource, String externalDocumentId);

    Optional<Invoice> findTopByCompanyIdAndNumberStartingWithOrderByNumberDesc(
            Long companyId, String prefix);

    List<Invoice> findByStatusAndDueDateBefore(
            InvoiceStatus status, LocalDate date);

    long countByCompanyIdAndStatus(Long companyId, InvoiceStatus status);

    @Query("""
            select coalesce(sum(i.totalGross), 0) from Invoice i
            where i.company.id = :companyId and i.status in :statuses
            """)
    BigDecimal sumTotalByCompanyAndStatuses(
            @Param("companyId") Long companyId,
            @Param("statuses") List<InvoiceStatus> statuses);

    @Query("""
            select coalesce(sum(i.totalGross), 0) from Invoice i
            where i.company.id = :companyId and i.status = :status
              and i.issueDate >= :from and i.issueDate < :to
            """)
    BigDecimal sumTotalByCompanyStatusAndPeriod(
            @Param("companyId") Long companyId,
            @Param("status") InvoiceStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}