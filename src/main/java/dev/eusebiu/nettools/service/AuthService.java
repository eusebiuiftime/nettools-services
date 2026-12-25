package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.dto.*;

public interface AuthService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void logout(LogoutRequest request);
}
