package com.eventplanner.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Generates, emails, and verifies 6-digit OTP codes for password reset.
 */
@Service
public class OtpService {

    private static final Duration OTP_TTL = Duration.ofMinutes(10);
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    public OtpService(JavaMailSender mailSender,
                      @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
    }

    public synchronized void sendPasswordResetOtp(String email) {
        if (mailUsername == null || mailUsername.isBlank()) {
            throw new IllegalStateException(
                    "SMTP is not configured. Set MAIL_USERNAME and MAIL_PASSWORD environment variables to send OTP emails.");
        }
        String normalized = normalize(email);
        OtpEntry previous = otpStore.get(normalized);
        if (previous != null && Instant.now().isBefore(previous.expiresAt.minus(OTP_TTL).plusSeconds(60))) {
            throw new IllegalStateException("Please wait one minute before requesting another code.");
        }
        otpStore.entrySet().removeIf(entry -> Instant.now().isAfter(entry.getValue().expiresAt));
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        otpStore.put(normalized, new OtpEntry(otp, Instant.now().plus(OTP_TTL)));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(normalized);
        message.setSubject("EventPlaner — Your Password Reset OTP");
        message.setText("""
                Hello,

                Your one-time verification code (OTP) to reset your EventPlaner password is:

                    %s

                This code expires in 10 minutes. If you did not request a password reset, please ignore this email.

                — EventPlaner Team
                """.formatted(otp));
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            otpStore.remove(normalized);
            throw new IllegalStateException("Email delivery is unavailable. Please try again later.");
        }
    }

    public synchronized void verifyOtp(String email, String otp) {
        String normalized = normalize(email);
        OtpEntry entry = otpStore.get(normalized);
        if (entry == null) {
            throw new IllegalArgumentException("Please request an OTP first.");
        }
        if (Instant.now().isAfter(entry.expiresAt)) {
            otpStore.remove(normalized);
            throw new IllegalArgumentException("Your OTP has expired. Please request a new one.");
        }
        if (entry.attempts >= MAX_ATTEMPTS) {
            otpStore.remove(normalized);
            throw new IllegalArgumentException("Too many invalid OTP attempts. Please request a new OTP.");
        }
        if (!entry.code.equals(otp == null ? "" : otp.trim())) {
            entry.attempts++;
            throw new IllegalArgumentException("Invalid OTP code. Please check your email and try again.");
        }
        otpStore.remove(normalized);
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static final class OtpEntry {
        private final String code;
        private final Instant expiresAt;
        private int attempts = 0;

        private OtpEntry(String code, Instant expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
        }
    }
}
