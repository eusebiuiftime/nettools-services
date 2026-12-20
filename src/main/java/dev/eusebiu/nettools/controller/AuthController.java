package dev.eusebiu.nettools.controller;

import dev.eusebiu.nettools.config.ApiResponse;
import dev.eusebiu.nettools.dto.ForgotPasswordDTO;
import dev.eusebiu.nettools.dto.LoginRequestDTO;
import dev.eusebiu.nettools.dto.RegisterRequestDTO;
import dev.eusebiu.nettools.dto.VerifyEmailRequestDTO;
import dev.eusebiu.nettools.service.AuthService;
import dev.eusebiu.nettools.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final VerificationService verificationService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO request) {
        this.authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Register successfully. Check your email address."));

    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequestDTO request) {
        this.verificationService.verifyCode(
                request.email(),
                request.code()
        );
        return ResponseEntity.ok(
                ApiResponse.ok("Verify email successfully.")
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerificationCode(String email) {
        this.verificationService.resendVerificationCode(email);
        return ResponseEntity.ok(
                ApiResponse.ok("Verification code resend successfully.")
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(
                ApiResponse.ok(this.authService.login(request))
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordDTO request) {
        this.authService.forgotPassword(request);
        return ResponseEntity.ok(
                ApiResponse.ok("If the account exists, you will receive a temporary password by email.")
        );
    }

}
