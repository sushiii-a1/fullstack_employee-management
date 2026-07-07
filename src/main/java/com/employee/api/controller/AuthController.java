package com.employee.api.controller;

import com.employee.api.dto.AuthDTO;
import com.employee.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/signup
     * Account activation: links an email to credentials for an existing employee record.
     */
    @PostMapping("/signup")
    public ResponseEntity<AuthDTO.MessageResponse> signup(
            @Valid @RequestBody AuthDTO.SignupRequest request) {

        authService.signup(request);
        return ResponseEntity.ok(new AuthDTO.MessageResponse("Account activated successfully"));
    }

    /**
     * POST /api/auth/login
     * Returns role, employeeId, and display name on success.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthDTO.LoginResponse> login(
            @Valid @RequestBody AuthDTO.LoginRequest request) {

        AuthDTO.LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    // --- Exception handlers scoped to this controller ---

    @ExceptionHandler(AuthService.EmailNotFoundException.class)
    public ResponseEntity<AuthDTO.MessageResponse> handleEmailNotFound(
            AuthService.EmailNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new AuthDTO.MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(AuthService.AccountAlreadyActivatedException.class)
    public ResponseEntity<AuthDTO.MessageResponse> handleAlreadyActivated(
            AuthService.AccountAlreadyActivatedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new AuthDTO.MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(AuthService.InvalidCredentialsException.class)
    public ResponseEntity<AuthDTO.MessageResponse> handleInvalidCredentials(
            AuthService.InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthDTO.MessageResponse(ex.getMessage()));
    }

    // TEMPORARY — remove after use
    @GetMapping("/hash")
    public String hash(@RequestParam String password) {
        return authService.hashPassword(password);
    }
}
