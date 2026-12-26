package com.eventplanner.controller;

import com.eventplanner.dto.ForgotPasswordForm;
import com.eventplanner.dto.LoginForm;
import com.eventplanner.dto.SignupForm;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    public static final String SESSION_USER_ID = "loggedInUserId";
    public static final String SESSION_REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
                        BindingResult bindingResult,
                        HttpSession session, HttpServletRequest request,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }
        try {
            User user = authService.authenticate(loginForm);
            request.changeSessionId();
            session.setAttribute(SESSION_USER_ID, user.getId());
            redirectAttributes.addFlashAttribute("authNotice", "Welcome back, " + firstNameOf(user.getFullName()) + "!");
            if (user.getRole() == UserRole.ADMIN) {
                session.removeAttribute(SESSION_REDIRECT_AFTER_LOGIN);
                return "redirect:/admin/dashboard";
            }
            if (user.getRole() == UserRole.DECORATOR) {
                session.removeAttribute(SESSION_REDIRECT_AFTER_LOGIN);
                return "redirect:/decorator/dashboard";
            }
            String redirectTarget = consumeSafeRedirect(session);
            return redirectTarget != null ? "redirect:" + redirectTarget : "redirect:/";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("authError", ex.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/signup")
    public String signupPage(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("signupForm")) {
            model.addAttribute("signupForm", new SignupForm());
        }
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("signupForm") SignupForm signupForm,
                         BindingResult bindingResult,
                         HttpSession session, HttpServletRequest request,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (signupForm.getPassword() != null && signupForm.getConfirmPassword() != null
                && !signupForm.getPassword().equals(signupForm.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }
        try {
            User user = authService.register(signupForm);
            request.changeSessionId();
            session.setAttribute(SESSION_USER_ID, user.getId());
            redirectAttributes.addFlashAttribute("authNotice", "Account created! Welcome to EventPlaner, " + firstNameOf(user.getFullName()) + ".");
            if (user.getRole() == UserRole.DECORATOR) {
                session.removeAttribute(SESSION_REDIRECT_AFTER_LOGIN);
                return "redirect:/decorator/dashboard";
            }
            String redirectTarget = consumeSafeRedirect(session);
            return redirectTarget != null ? "redirect:" + redirectTarget : "redirect:/";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("authError", ex.getMessage());
            return "auth/signup";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("authNotice", "You have been signed out.");
        return "redirect:/";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        if (!model.containsAttribute("forgotPasswordForm")) {
            model.addAttribute("forgotPasswordForm", new ForgotPasswordForm());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password/send-otp")
    public String sendResetOtp(@RequestParam String email,
                               RedirectAttributes redirectAttributes) {
        ForgotPasswordForm form = new ForgotPasswordForm();
        form.setEmail(email == null ? "" : email.trim());
        redirectAttributes.addFlashAttribute("forgotPasswordForm", form);
        try {
            authService.sendPasswordResetOtp(email);
            redirectAttributes.addFlashAttribute("otpSentMessage",
                    "A 6-digit OTP has been sent to " + form.getEmail() + ". It expires in 10 minutes.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("authError", ex.getMessage());
        }
        return "redirect:/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String resetPassword(@Valid @ModelAttribute("forgotPasswordForm") ForgotPasswordForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (form.getNewPassword() != null && form.getConfirmPassword() != null
                && !form.getNewPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (bindingResult.hasErrors()) {
            return "auth/forgot-password";
        }
        try {
            authService.resetPassword(form);
            redirectAttributes.addFlashAttribute("authSuccess", "Password updated successfully! Sign in with your new password.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("authError", ex.getMessage());
            return "auth/forgot-password";
        }
    }

    private String consumeSafeRedirect(HttpSession session) {
        Object raw = session.getAttribute(SESSION_REDIRECT_AFTER_LOGIN);
        session.removeAttribute(SESSION_REDIRECT_AFTER_LOGIN);
        if (raw instanceof String path && path.startsWith("/") && !path.startsWith("//")
                && !path.contains("\\") && !path.contains("\r") && !path.contains("\n")
                && !path.startsWith("/login") && !path.startsWith("/signup")) {
            return path;
        }
        return null;
    }

    private String firstNameOf(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "Friend";
        }
        return fullName.trim().split("\\s+")[0];
    }
}
