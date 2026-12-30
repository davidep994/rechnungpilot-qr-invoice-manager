package com.davidepinna.rechnungpilot.invoice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByCompanyIdOrderByIssueDateDescIdDesc(Long companyId);

    Optional<Invoice> findByIdAndCompanyId(Long id, Long companyId);

    Optional<Invoice> findTopByCompanyIdAndNumberStartingWithOrderByNumberDesc(
            Long companyId, String prefix);
}