package dev.eusebiu.nettools.controller;

import dev.eusebiu.nettools.config.ApiResponse;
import dev.eusebiu.nettools.dto.*;
import dev.eusebiu.nettools.service.AuthService;
import dev.eusebiu.nettools.service.RefreshTokenService;
import dev.eusebiu.nettools.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final VerificationService verificationService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request
    ) {
        this.authService.register(request);
        return ResponseEntity.ok(
                ApiResponse.ok("Register successfully. Check your email address.")
        );
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(
            @RequestBody VerifyEmailRequest request
    ) {
        this.verificationService.verifyCode(
                request.email(),
                request.code()
        );
        return ResponseEntity.ok(
                ApiResponse.ok("Verify email successfully.")
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerificationCode(
            @RequestBody ResendVerificationCodeRequest request
    ) {
        this.verificationService.resendVerificationCode(request.email());
        return ResponseEntity.ok(
                ApiResponse.ok("Verification code resend successfully.")
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request
    ){
        return ResponseEntity.ok(
                ApiResponse.ok(this.authService.login(request))
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody ForgotPasswordRequest request
    ){
        this.authService.forgotPassword(request);
        return ResponseEntity.ok(
                ApiResponse.ok("If the account exists, you will receive a temporary password by email.")
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody ResetPasswordRequest request)
    {
        this.authService.resetPassword(request);
        return ResponseEntity.ok(
                ApiResponse.ok("Password reset successfully")
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @RequestBody RefreshRequest request
    ) {
        return  ResponseEntity.ok(
                ApiResponse.ok(this.refreshTokenService.refresh(request))
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody LogoutRequest request) {
        this.authService.logout(request);
        return ResponseEntity.ok(
                ApiResponse.ok("Logged out successfully")
        );
    }
}
