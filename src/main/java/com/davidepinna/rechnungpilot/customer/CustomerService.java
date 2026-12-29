package com.davidepinna.rechnungpilot.customer;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.company.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;

    public CustomerService(CustomerRepository customerRepository,
                           CompanyRepository companyRepository) {
        this.customerRepository = customerRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerDtos.CustomerResponse> list(Long companyId) {
        return customerRepository.findByCompanyIdOrderByNameAsc(companyId).stream()
                .map(CustomerDtos.CustomerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerDtos.CustomerResponse get(Long companyId, Long customerId) {
        return CustomerDtos.CustomerResponse.from(findOwned(companyId, customerId));
    }

    @Transactional
    public CustomerDtos.CustomerResponse create(Long companyId,
                                                CustomerDtos.CustomerRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> ApiException.notFound("COMPANY_NOT_FOUND",
                        "Company not found"));
        Customer customer = new Customer(company, request.name(),
                toAddress(request), request.email());
        return CustomerDtos.CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerDtos.CustomerResponse update(Long companyId, Long customerId,
                                                CustomerDtos.CustomerRequest request) {
        Customer customer = findOwned(companyId, customerId);
        customer.update(request.name(), toAddress(request), request.email());
        return CustomerDtos.CustomerResponse.from(customer);
    }

    @Transactional
    public void delete(Long companyId, Long customerId) {
        customerRepository.delete(findOwned(companyId, customerId));
    }

    private Customer findOwned(Long companyId, Long customerId) {
        return customerRepository.findByIdAndCompanyId(customerId, companyId)
                .orElseThrow(() -> ApiException.notFound("CUSTOMER_NOT_FOUND",
                        "Customer not found"));
    }

    private Address toAddress(CustomerDtos.CustomerRequest request) {
        return new Address(
                request.address().street(),
                request.address().buildingNumber(),
                request.address().postalCode(),
                request.address().city(),
                request.address().country());
    }
}