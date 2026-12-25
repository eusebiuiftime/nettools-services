package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.dto.AccountResponse;
import dev.eusebiu.nettools.dto.ChangePasswordRequest;
import dev.eusebiu.nettools.dto.UpdateNicknameRequest;

public interface AccountService {

    void changePassword(String email, ChangePasswordRequest request);

    AccountResponse getProfile(String email);

    void updateNickname(String email, UpdateNicknameRequest request);

    void logoutAll(String email);
}
