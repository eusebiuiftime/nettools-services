package dev.eusebiu.nettools.service;

public interface EmailService {

    void sendVerificationEmail(String email, String code, int minutes);

    void sendTemporaryPasswordEmail(String email, String temporaryPassword, int minutes);
}
