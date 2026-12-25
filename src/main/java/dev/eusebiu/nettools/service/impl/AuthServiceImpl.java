package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.dto.*;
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
import dev.eusebiu.nettools.service.RefreshTokenService;
import dev.eusebiu.nettools.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        log.info("User registration started");
        RegisterRequest requestNormalized = validateAndNormalize(request);

        if (this.userRepository.existsByEmail(requestNormalized.email())) {
            throw new UserAlreadyExistException("Email is already registered");
        }

        if (this.userRepository.existsByNicknameIgnoreCase(requestNormalized.nickname())) {
            throw new NicknameAlreadyExistsException("Nickname is already registered");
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
    public LoginResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = this.authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password()
                    )
            );
        } catch (BadCredentialsException e) {
            return temporaryLogin(request);
        }
        return createSession(authentication);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        log.info("Password recovery requested");

        var user = this.userRepository.findByEmailIgnoreCase(request.email())
                .orElse(null);

        if (user == null) {
            log.debug("Password recovery skipped: user not found");
            return;
        }

        if (!isAccountActive(user)) {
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

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        var user = this.userRepository.findForUpdateByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!isTemporaryPasswordValid(user, request.temporaryPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        ValidationUtils.validatePassword(request.newPassword());

        if (request.newPassword().equals(request.temporaryPassword())) {
            throw new IllegalArgumentException("Choose a different password");
        }

        user.setPasswordHash(this.passwordEncoder.encode(request.newPassword()));
        user.setTemporaryPasswordHash(null);
        user.setTemporaryPasswordExpiresAt(null);
        this.userRepository.save(user);
    }

    @Override
    public void logout(LogoutRequest request) {
        this.refreshTokenService.revokeSession(request.refreshToken());
    }

    private RegisterRequest validateAndNormalize(RegisterRequest request) {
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
        return new RegisterRequest(
                nickname,
                email,
                request.password()
        );
    }

    private LoginResponse createSession(Authentication authentication) {
        var user = this.userRepository
                .findForUpdateByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String accessToken = this.jwtService.generateAccessToken(
                authentication.getName(),
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
        String refreshToken = this.refreshTokenService.createRefreshToken(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .passwordResetRequired(false)
                .build();
    }

    private LoginResponse temporaryLogin(LoginRequest request) {
        var user = this.userRepository.findByEmailIgnoreCase(request.email())
                .orElse(null);

        if (user == null || !isTemporaryPasswordValid(user, request.password())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return LoginResponse.builder()
                .accessToken(null)
                .refreshToken(null)
                .tokenType(null)
                .passwordResetRequired(true)
                .build();
    }

    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[9];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private boolean isAccountActive(User user) {
        return Boolean.TRUE.equals(user.getEnabled())
                && Boolean.TRUE.equals(user.getEmailVerified());
    }

    private boolean isTemporaryPasswordValid(User user, String password) {
        return isAccountActive(user)
                && password != null
                && user.getTemporaryPasswordHash() != null
                && user.getTemporaryPasswordExpiresAt() != null
                && Instant.now().isBefore(user.getTemporaryPasswordExpiresAt())
                && passwordEncoder.matches(password, user.getTemporaryPasswordHash());
    }
}
