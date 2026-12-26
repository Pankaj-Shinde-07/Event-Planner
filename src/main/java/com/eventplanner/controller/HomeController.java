package com.eventplanner.controller;

import com.eventplanner.service.ThemeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ThemeService themeService;

    public HomeController(ThemeService themeService) {
        this.themeService = themeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("themes", themeService.findActiveThemes().stream().limit(3).toList());
        return "index";
    }
}
