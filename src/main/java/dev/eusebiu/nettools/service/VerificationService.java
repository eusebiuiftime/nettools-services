package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.entity.User;

public interface VerificationService {

    void sendVerificationCode(Long userId);

    void resendVerificationCode(String email);

    void verifyCode(String email, String code);
}
