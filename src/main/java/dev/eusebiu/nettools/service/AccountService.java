package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.dto.ChangePasswordRequest;

public interface AccountService {

    void changePassword(String email, ChangePasswordRequest request);


}
