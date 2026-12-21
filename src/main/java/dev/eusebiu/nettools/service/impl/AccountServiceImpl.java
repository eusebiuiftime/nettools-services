package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.dto.ChangePasswordRequest;
import dev.eusebiu.nettools.repository.UserRepository;
import dev.eusebiu.nettools.service.AccountService;
import dev.eusebiu.nettools.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        var user = this.userRepository
                .findForUpdateByIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid credential"));

        if (!Boolean.TRUE.equals(user.getEnabled())
                || !Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BadCredentialsException("Invalid credential");
        }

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
}
