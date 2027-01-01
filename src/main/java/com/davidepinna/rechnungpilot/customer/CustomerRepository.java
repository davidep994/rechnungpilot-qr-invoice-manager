package com.davidepinna.rechnungpilot.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByCompanyIdOrderByNameAsc(Long companyId);

    Optional<Customer> findByIdAndCompanyId(Long id, Long companyId);

    Optional<Customer> findFirstByCompanyIdAndNameIgnoreCase(Long companyId, String name);
}