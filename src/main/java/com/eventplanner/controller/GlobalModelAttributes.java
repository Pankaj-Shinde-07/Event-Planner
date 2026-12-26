package com.eventplanner.controller;

import com.eventplanner.entity.User;
import com.eventplanner.config.CsrfInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import com.eventplanner.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    public GlobalModelAttributes(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpServletRequest request) {
        return (String) request.getAttribute(CsrfInterceptor.TOKEN);
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        Object userId = session.getAttribute(AuthController.SESSION_USER_ID);
        if (userId instanceof Long id) {
            return userRepository.findById(id).orElse(null);
        }
        return null;
    }
}
