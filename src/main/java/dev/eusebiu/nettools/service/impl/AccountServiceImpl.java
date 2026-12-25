package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.dto.AccountResponse;
import dev.eusebiu.nettools.dto.ChangePasswordRequest;
import dev.eusebiu.nettools.dto.UpdateNicknameRequest;
import dev.eusebiu.nettools.entity.User;
import dev.eusebiu.nettools.exception.NicknameAlreadyExistsException;
import dev.eusebiu.nettools.exception.UserNotFoundException;
import dev.eusebiu.nettools.repository.UserRepository;
import dev.eusebiu.nettools.service.AccountService;
import dev.eusebiu.nettools.service.RefreshTokenService;
import dev.eusebiu.nettools.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        var user = getAuthenticatedUser(email);

        if (request.currentPassword() == null
                || !this.passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid current password");
        }

        ValidationUtils.validatePassword(request.newPassword());

        if (request.newPassword().equals(request.currentPassword())) {
            throw new IllegalArgumentException("Choose a different password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setTemporaryPasswordHash(null);
        user.setTemporaryPasswordExpiresAt(null);
        this.userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getProfile(String email) {
        var user = getAuthenticatedUser(email);

        return AccountResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .emailVerified(user.getEmailVerified())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .toList())
                .build();
    }

    @Override
    @Transactional
    public void updateNickname(String email, UpdateNicknameRequest request) {
        var user = getAuthenticatedUser(email);

        if (request.nickname() == null || request.nickname().isBlank()) {
            throw new IllegalArgumentException("Nickname is required");
        }

        String newNickname = request.nickname().trim();

        if (this.userRepository.existsNicknameForAnotherUser(newNickname, user.getId())) {
            throw new NicknameAlreadyExistsException("Nickname already registered");
        }

        user.setNickname(newNickname);
        this.userRepository.save(user);
    }

    @Override
    public void logoutAll(String email) {
        this.refreshTokenService.revokeAllSessions(email);
    }

    private User getAuthenticatedUser(String email) {
        var user = this.userRepository.findForUpdateByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!Boolean.TRUE.equals(user.getEnabled())
                || !Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new AccessDeniedException("Account is unavailable");
        }

        return user;
    }
}
