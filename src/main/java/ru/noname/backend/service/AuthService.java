package ru.noname.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.noname.backend.dto.AuthResponse;
import ru.noname.backend.exception.ConflictException;
import ru.noname.backend.exception.UnauthorizedException;
import ru.noname.backend.dto.LoginRequest;
import ru.noname.backend.dto.RefreshRequest;
import ru.noname.backend.dto.RegisterRequest;
import ru.noname.backend.dto.RegisterTabletRequest;
import ru.noname.backend.entity.Employee;
import ru.noname.backend.entity.Place;
import ru.noname.backend.entity.Session;
import ru.noname.backend.exception.NotFoundException;
import ru.noname.backend.repository.EmployeeRepository;
import ru.noname.backend.repository.PlaceRepository;
import ru.noname.backend.repository.SessionRepository;
import ru.noname.backend.security.JwtService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final SessionRepository sessionRepository;
    private final PlaceRepository placeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (employeeRepository.existsByName(request.name())) {
            throw new ConflictException("Employee with this name already exists");
        }
        Employee employee = new Employee();
        employee.setName(request.name());
        employee.setPassword(passwordEncoder.encode(request.password()));
        employee.setRole("default");
        employeeRepository.save(employee);

        log.info("Registered new employee: {}", employee.getName());
        return createSession(employee);
    }

    @Transactional
    public AuthResponse registerTablet(RegisterTabletRequest request) {
        if (employeeRepository.existsByName(request.name())) {
            throw new ConflictException("Employee with this name already exists");
        }
        Place place = placeRepository.findById(request.placeId())
                .orElseThrow(() -> new NotFoundException("Place not found"));
        Employee employee = new Employee();
        employee.setName(request.name());
        employee.setPassword(passwordEncoder.encode(request.password()));
        employee.setRole("tablet");
        employee.setPlace(place);
        employeeRepository.save(employee);

        log.info("Registered tablet: {} for place {}", employee.getName(), place.getId());
        return createSession(employee);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByName(request.name())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), employee.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        log.debug("Employee {} authenticated", employee.getName());
        return createSession(employee);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String tokenHash = hashToken(request.refreshToken());
        Session session = sessionRepository.findByRefreshToken(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (session.isExpired()) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        session.setExpired(true);
        sessionRepository.save(session);

        log.debug("Refreshed session for employee {}", session.getEmployee().getId());
        return createSession(session.getEmployee());
    }

    private AuthResponse createSession(Employee employee) {
        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        Session session = new Session();
        session.setEmployee(employee);
        session.setRefreshToken(tokenHash);
        session.setExpired(false);
        sessionRepository.save(session);

        return new AuthResponse(
                jwtService.generate(employee.getId()),
                jwtService.getAccessTokenExpirationMs(),
                rawToken
        );
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
