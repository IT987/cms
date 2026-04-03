package com.igor.cms.service.password;

public interface PasswordService {

    String encode(String rawPassword);

    void updatePassword(Long userId, String newPassword);

    void createResetToken(String email);

    void resetPassword(String tokenValue, String password, String confirmPassword);

    void setupAdminPassword(String email, String password, String confirmPassword);
}