package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.dto.ForgotPasswordDTO;
import dev.eusebiu.nettools.dto.LoginRequestDTO;
import dev.eusebiu.nettools.dto.LoginResponseDTO;
import dev.eusebiu.nettools.dto.RegisterRequestDTO;
import dev.eusebiu.nettools.entity.Role;
import dev.eusebiu.nettools.entity.User;
import dev.eusebiu.nettools.enums.RoleEnum;
import dev.eusebiu.nettools.event.TemporaryPasswordEvent;
import dev.eusebiu.nettools.event.UserRegisteredEvent;
import dev.eusebiu.nettools.exception.InvalidRegistrationException;
import dev.eusebiu.nettools.exception.NicknameAlreadyExistsException;
import dev.eusebiu.nettools.exception.UserAlreadyExistException;
import dev.eusebiu.nettools.repository.RoleRepository;
import dev.eusebiu.nettools.repository.UserRepository;
import dev.eusebiu.nettools.security.JwtService;
import dev.eusebiu.nettools.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public void register(RegisterRequestDTO request) {
        log.info("User registration started");
        RegisterRequestDTO requestNormalized = validateAndNormalize(request);

        if (this.userRepository.existsByEmail(requestNormalized.email())) {
            throw new UserAlreadyExistException("User with email %s already exist"
                    .formatted(requestNormalized.email())
            );
        }

        if (this.userRepository.existsByNicknameIgnoreCase(requestNormalized.nickname())) {
            throw new NicknameAlreadyExistsException("Nickname %s already registered"
                    .formatted(requestNormalized.nickname())
            );
        }

        var role = roleRepository.findByName(RoleEnum.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("ROLE_USER not found"));

        String password = passwordEncoder.encode(requestNormalized.password());

        var user = User.builder()
                .email(requestNormalized.email())
                .nickname(requestNormalized.nickname())
                .passwordHash(password)
                .enabled(true)
                .emailVerified(false)
                .build();
        user.getRoles().add(role);
        this.userRepository.save(user);

        log.debug("User persisted, awaiting commit: userId={}", user.getId());

        this.applicationEventPublisher.publishEvent(
                new UserRegisteredEvent(user.getId())
        );
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        String token = this.jwtService.generateAccessToken(authentication);
        return new LoginResponseDTO(token, "Bearer");
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordDTO request) {
        log.info("Password recovery requested");

        var user = this.userRepository.findByEmailIgnoreCase(request.email())
                .orElse(null);

        if (user == null) {
            log.debug("Password recovery skipped: user not found");
            return;
        }

        if (!Boolean.TRUE.equals(user.getEnabled())
                || !Boolean.TRUE.equals(user.getEmailVerified())) {
            log.debug("Password recovery skipped: account disabled or email unverified");
            return;
        }

        int expiration = 15;
        String temporaryPassword = generateTemporaryPassword();

        user.setTemporaryPasswordHash(
                this.passwordEncoder.encode(temporaryPassword)
        );

        user.setTemporaryPasswordExpiresAt(
                Instant.now().plus(expiration, ChronoUnit.MINUTES)
        );

        this.userRepository.save(user);

        this.applicationEventPublisher.publishEvent(
                new TemporaryPasswordEvent(user.getEmail(), temporaryPassword, expiration)
        );
        log.debug("TemporaryPasswordEvent published, awaiting commit: userId={}", user.getId());
    }

    private RegisterRequestDTO validateAndNormalize(RegisterRequestDTO request) {
        if (request == null
                || request.email() == null || request.email().isBlank()
                || request.nickname() == null || request.nickname().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new InvalidRegistrationException("All fields are required");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String nickname = request.nickname().trim();

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new InvalidRegistrationException("Invalid email format");
        }

        if (email.length() > 255 || nickname.length() > 50) {
            throw new InvalidRegistrationException("Email or nickname is too long");
        }

        if (request.password().length() < 8) {
            throw new InvalidRegistrationException("Password must contain at least 8 characters");
        }
        return new RegisterRequestDTO(
                nickname,
                email,
                request.password()
        );
    }

    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();

        byte[] bytes = new byte[9];
        random.nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }
}
