package dev.eusebiu.nettools.exception.handler;

import dev.eusebiu.nettools.config.ApiResponse;
import dev.eusebiu.nettools.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WakeOnLanException.class)
    public ResponseEntity<?> handleWakeOnLanException(WakeOnLanException e) {
        log.error("Wake-on-LAN failed", e);
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status)
                .body(ApiResponse.error(e.getMessage(), status));

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception e) {
        log.error("Unexpected error", e);
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("An unexpected error occurred", status));
    }

    @ExceptionHandler({UserAlreadyExistException.class, NicknameAlreadyExistsException.class})
    public ResponseEntity<?> handleRegistrationConflict(RuntimeException e) {
        log.warn("Registration conflict: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Unable to register with the provided details", status));
    }

    @ExceptionHandler(InvalidRegistrationException.class)
    public ResponseEntity<?> handleInvalidRegistrationException(InvalidRegistrationException e) {
        log.warn("Invalid registration exception: {}", e.getMessage());
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return  ResponseEntity.status(status)
                .body(ApiResponse.error(e.getMessage(), status));
    }

    @ExceptionHandler(VerificationCodeException.class)
    public ResponseEntity<?> handleVerificationCodeException(VerificationCodeException e) {
        log.warn("Verification code exception: {}", e.getMessage());
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Invalid verification code", status));
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<?> handleInvalidRequest(RuntimeException e) {
        log.warn("Invalid request: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Invalid request", status));
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class, AccountStatusException.class})
    public ResponseEntity<?> handleInvalidCredentials(RuntimeException e) {
        log.warn("Authentication failed: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Invalid credentials", status));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDeniedException(RuntimeException e) {
        log.warn("Access denied: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.FORBIDDEN;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Access denied", status));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFoundException(RuntimeException e) {
        log.warn("User not found: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("User not found", status));
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<?> handleInvalidRefreshTokenException(InvalidRefreshTokenException e) {
        log.warn("Invalid refresh token: {}", e.getClass().getSimpleName());
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
                .body(ApiResponse.error("Invalid refresh token", status));
    }
}
