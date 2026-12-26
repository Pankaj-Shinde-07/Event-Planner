package com.eventplanner.service.impl;

import com.eventplanner.dto.ForgotPasswordForm;
import com.eventplanner.dto.LoginForm;
import com.eventplanner.dto.SignupForm;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.AuthService;
import com.eventplanner.service.OtpService;
import com.eventplanner.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;

    public AuthServiceImpl(UserRepository userRepository, OtpService otpService) {
        this.userRepository = userRepository;
        this.otpService = otpService;
    }

    @Override
    public User register(SignupForm form) {
        String normalizedEmail = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with that email already exists. Try signing in.");
        }
        String phone = form.getPhone() == null ? "" : form.getPhone().trim();
        UserRole assignedRole = "DECORATOR".equalsIgnoreCase(form.getAccountRole())
                ? UserRole.DECORATOR
                : UserRole.CUSTOMER;
        User user = new User(form.getFullName().trim(), normalizedEmail, phone, assignedRole);
        user.setPasswordHash(PasswordUtil.hash(form.getPassword()));
        if (form.getCity() != null && !form.getCity().isBlank()) {
            user.setCity(form.getCity().trim());
        }
        if (assignedRole == UserRole.DECORATOR) {
            user.setSpecialty(form.getSpecialty() != null && !form.getSpecialty().isBlank()
                    ? form.getSpecialty().trim()
                    : "All Celebrations & Balloon Styling");
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User authenticate(LoginForm form) {
        String normalizedEmail = form.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));
        if (!PasswordUtil.matches(form.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public void sendPasswordResetOtp(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Please enter your registered email address.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("No account found with that email address.");
        }
        otpService.sendPasswordResetOtp(normalizedEmail);
    }

    @Override
    public void resetPassword(ForgotPasswordForm form) {
        String normalizedEmail = form.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email address."));
        otpService.verifyOtp(normalizedEmail, form.getOtp());
        user.setPasswordHash(PasswordUtil.hash(form.getNewPassword()));
        userRepository.save(user);
    }
}
