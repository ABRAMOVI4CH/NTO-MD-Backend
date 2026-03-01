package ru.noname.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.noname.backend.dto.AuthResponse;
import ru.noname.backend.dto.LoginRequest;
import ru.noname.backend.dto.MeResponse;
import ru.noname.backend.dto.RefreshRequest;
import ru.noname.backend.dto.RegisterRequest;
import ru.noname.backend.dto.RegisterTabletRequest;
import ru.noname.backend.repository.EmployeeRepository;
import ru.noname.backend.service.AuthService;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Registration, login, refresh tokens")
public class AuthController {
    private final AuthService authService;
    private final EmployeeRepository employeeRepository;

    @PostMapping("/register")
    @Operation(summary = "Register new employee")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "409", description = "Employee already exists")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/register/tablet")
    @Operation(summary = "Register tablet (employee tied to a place)")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "409", description = "Employee already exists")
    @ApiResponse(responseCode = "404", description = "Place not found")
    public ResponseEntity<AuthResponse> registerTablet(@RequestBody @Valid RegisterTabletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerTablet(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login")
    @ApiResponse(responseCode = "200", description = "Success")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    @ApiResponse(responseCode = "200", description = "New token pair")
    @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    public ResponseEntity<AuthResponse> refresh(@RequestBody @Valid RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Current user info")
    @ApiResponse(responseCode = "200", description = "Success")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UUID id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return ResponseEntity.ok(
                employeeRepository.findByIdWithPlace(id)
                        .map(e -> new MeResponse(e.getId(), e.getName(), e.getRole(),
                                e.getPlace() != null ? e.getPlace().getId() : null,
                                e.getPlace() != null ? e.getPlace().getName() : null,
                                e.getCreatedAt()))
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"))
        );
    }
}
