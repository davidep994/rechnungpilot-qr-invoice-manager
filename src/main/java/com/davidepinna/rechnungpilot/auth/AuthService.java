package com.davidepinna.rechnungpilot.auth;

import com.davidepinna.rechnungpilot.common.Address;
import com.davidepinna.rechnungpilot.common.ApiException;
import com.davidepinna.rechnungpilot.company.Company;
import com.davidepinna.rechnungpilot.company.CompanyRepository;
import com.davidepinna.rechnungpilot.qrbill.IbanValidator;
import com.davidepinna.rechnungpilot.user.AppUser;
import com.davidepinna.rechnungpilot.user.AppUserRepository;
import com.davidepinna.rechnungpilot.user.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CompanyRepository companyRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(CompanyRepository companyRepository,
                       AppUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("EMAIL_ALREADY_REGISTERED",
                    "An account with this email already exists");
        }
        String iban = IbanValidator.normalize(request.iban());
        if (!IbanValidator.isValidSwissIban(iban)) {
            throw ApiException.badRequest("INVALID_IBAN",
                    "IBAN must be a valid Swiss or Liechtenstein IBAN");
        }
        Address address = new Address(
                request.address().street(),
                request.address().buildingNumber(),
                request.address().postalCode(),
                request.address().city(),
                request.address().country());
        Company company = companyRepository.save(new Company(
                request.companyName(), address, iban, request.vatNumber(), email));
        AppUser user = userRepository.save(new AppUser(
                company, email, passwordEncoder.encode(request.password()), Role.OWNER));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.badRequest("INVALID_CREDENTIALS",
                        "Email or password is incorrect"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.badRequest("INVALID_CREDENTIALS",
                    "Email or password is incorrect");
        }
        return toResponse(user);
    }

    private AuthDtos.AuthResponse toResponse(AppUser user) {
        Company company = user.getCompany();
        return new AuthDtos.AuthResponse(
                jwtService.issueToken(user),
                user.getId(),
                company.getId(),
                company.getName(),
                user.getEmail(),
                user.getRole().name(),
                IbanValidator.isQrIban(company.getIban()));
    }
}