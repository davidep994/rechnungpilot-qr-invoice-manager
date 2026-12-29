package com.davidepinna.rechnungpilot.customer;

import com.davidepinna.rechnungpilot.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerDtos.CustomerResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return customerService.list(CurrentUser.companyId(jwt));
    }

    @GetMapping("/{id}")
    public CustomerDtos.CustomerResponse get(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable Long id) {
        return customerService.get(CurrentUser.companyId(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDtos.CustomerResponse create(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody CustomerDtos.CustomerRequest request) {
        return customerService.create(CurrentUser.companyId(jwt), request);
    }

    @PutMapping("/{id}")
    public CustomerDtos.CustomerResponse update(@AuthenticationPrincipal Jwt jwt,
                                                @PathVariable Long id,
                                                @Valid @RequestBody CustomerDtos.CustomerRequest request) {
        return customerService.update(CurrentUser.companyId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        customerService.delete(CurrentUser.companyId(jwt), id);
    }
}