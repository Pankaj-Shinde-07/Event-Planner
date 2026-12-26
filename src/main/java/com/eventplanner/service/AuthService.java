package com.eventplanner.service;

import com.eventplanner.dto.ForgotPasswordForm;
import com.eventplanner.dto.LoginForm;
import com.eventplanner.dto.SignupForm;
import com.eventplanner.entity.User;

public interface AuthService {
    User register(SignupForm form);
    User authenticate(LoginForm form);
    void sendPasswordResetOtp(String email);
    void resetPassword(ForgotPasswordForm form);
}
