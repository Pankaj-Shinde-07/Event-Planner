package com.eventplanner.controller;

import com.eventplanner.entity.User;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public ReviewController(ReviewService reviewService, UserRepository userRepository) {
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    @PostMapping("/reviews")
    public String addReview(@RequestParam String targetType,
                            @RequestParam Long targetId,
                            @RequestParam(required = false) String reviewerName,
                            @RequestParam(required = false) String reviewerCity,
                            @RequestParam(defaultValue = "5") int rating,
                            @RequestParam String comment,
                            @RequestParam(defaultValue = "/themes") String returnUrl,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        String effectiveName = reviewerName;
        if ((effectiveName == null || effectiveName.isBlank())
                && session.getAttribute(AuthController.SESSION_USER_ID) instanceof Long uid) {
            effectiveName = userRepository.findById(uid).map(User::getFullName).orElse("Verified Host");
        }
        try {
            reviewService.addReview(targetType, targetId, effectiveName, reviewerCity, rating, comment);
            redirectAttributes.addFlashAttribute("reviewSuccess", "Thank you! Your review has been published.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("reviewError", ex.getMessage());
        }
        String safeRedirect = (returnUrl != null && returnUrl.startsWith("/")
                && !returnUrl.startsWith("//") && !returnUrl.contains("\\")
                && !returnUrl.contains("\r") && !returnUrl.contains("\n")) ? returnUrl : "/themes";
        return "redirect:" + safeRedirect;
    }
}
