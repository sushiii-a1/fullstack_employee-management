package com.employee.api.service;

import com.employee.api.dto.AuthDTO;
import com.employee.api.model.Employee;
import com.employee.api.model.UserCredential;
import com.employee.api.repository.EmployeeRepository;
import com.employee.api.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final UserCredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Account activation: verifies the email exists in the employee table and
     * has not yet been activated, then creates credentials with the "employee" role.
     */
    public void signup(AuthDTO.SignupRequest request) {
        String email = request.getEmail();

        // 1. Email must exist in the employee table
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new EmailNotFoundException(
                        "No employee account found for this email address."));

        // 2. Must not already have credentials (i.e. not yet activated)
        if (credentialRepository.existsByEmail(email)) {
            throw new AccountAlreadyActivatedException(
                    "An account with this email already exists.");
        }

        // 3. Create credentials linked to the employee record
        UserCredential credential = UserCredential.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role("employee")
                .employee(employee)
                .build();

        credentialRepository.save(credential);
    }

    /**
     * Login: validates credentials and returns role + employee identity.
     */
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest request) {
        System.out.println("DEBUG login attempt for email: [" + request.getEmail() + "]");
        System.out.println("DEBUG login attempt for password: [" + request.getPassword() + "]");

        UserCredential credential = credentialRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println("DEBUG email not found in user_credentials");
                    return new InvalidCredentialsException("Invalid email or password");
                });

        System.out.println("DEBUG found credential id=" + credential.getId() + " role=" + credential.getRole());
        System.out.println("DEBUG stored hash: [" + credential.getPasswordHash() + "]");

        boolean matches = passwordEncoder.matches(request.getPassword(), credential.getPasswordHash());
        System.out.println("DEBUG password matches: " + matches);

        if (!matches) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        Long employeeId = credential.getEmployee() != null ? credential.getEmployee().getId() : null;
        String username = credential.getEmployee() != null
                ? credential.getEmployee().getName()
                : credential.getEmail();

        return new AuthDTO.LoginResponse(credential.getRole(), employeeId, username);
    }

    // --- Custom exceptions (package-private, handled in controller) ---

    public static class EmailNotFoundException extends RuntimeException {
        public EmailNotFoundException(String message) { super(message); }
    }

    public static class AccountAlreadyActivatedException extends RuntimeException {
        public AccountAlreadyActivatedException(String message) { super(message); }
    }

    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) { super(message); }
    }

    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }
}
