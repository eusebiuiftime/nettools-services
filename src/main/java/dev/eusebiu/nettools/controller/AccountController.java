package dev.eusebiu.nettools.controller;

import dev.eusebiu.nettools.config.ApiResponse;
import dev.eusebiu.nettools.dto.ChangePasswordRequest;
import dev.eusebiu.nettools.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        this.accountService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok(
                ApiResponse.ok("Password changed successfully")
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        return ResponseEntity.ok(
                ApiResponse.ok(
                        this.accountService.getProfile(authentication.getName())
                )
        );
    }

    @PostMapping("/logout-all")
    public ResponseEntity<?> logoutAll(Authentication authentication) {
        this.accountService.logoutAll(authentication.getName());
        return ResponseEntity.ok(
                ApiResponse.ok("All sessions revoked successfully")
        );
    }
}
