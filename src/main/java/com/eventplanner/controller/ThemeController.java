package com.eventplanner.controller;

import com.eventplanner.service.ReviewService;
import com.eventplanner.service.ThemeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/themes")
public class ThemeController {

    private final ThemeService themeService;
    private final ReviewService reviewService;

    public ThemeController(ThemeService themeService, ReviewService reviewService) {
        this.themeService = themeService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("themes", themeService.findActiveThemes());
        model.addAttribute("reviewsByTheme", reviewService.getReviewsGroupedByTarget("THEME"));
        model.addAttribute("avgRatingByTheme", reviewService.getAverageRatings("THEME"));
        return "themes/list";
    }
}
