package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.client.EmailClient;
import dev.eusebiu.nettools.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final EmailClient emailClient;

    @Value("classpath:templates/email-verification.html")
    private Resource verificationTemplate;

    @Value("classpath:templates/password-recovery.html")
    private Resource passwordRecoveryTemplate;

    @Override
    public void sendVerificationEmail(String email, String code, int minutes) {
        String html = loadTemplate(verificationTemplate, minutes)
                .replace("{{CODE}}", code);

        this.emailClient.send(email, "%s is your NetTools verification code".formatted(code), html);
    }

    @Override
    public void sendTemporaryPasswordEmail(String email, String temporaryPassword, int minutes) {
        String html = loadTemplate(passwordRecoveryTemplate, minutes)
                .replace("{{PASSWORD}}", temporaryPassword);

        this.emailClient.send(email, "Your temporary NetTools password", html);
    }

    private String loadTemplate(Resource template, int minutes) {
        try {
            return template.getContentAsString(StandardCharsets.UTF_8)
                    .replace("{{minutes}}", String.valueOf(minutes));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load email template", e);
        }
    }
}
