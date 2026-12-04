package com.eventplanner.controller;

import com.eventplanner.service.DecorationItemService;
import com.eventplanner.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/decorations")
public class DecorationItemController {

    private final DecorationItemService decorationItemService;
    private final ReviewService reviewService;

    public DecorationItemController(DecorationItemService decorationItemService, ReviewService reviewService) {
        this.decorationItemService = decorationItemService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", decorationItemService.findActiveItems());
        model.addAttribute("reviewsByItem", reviewService.getReviewsGroupedByTarget("DECORATION"));
        model.addAttribute("avgRatingByItem", reviewService.getAverageRatings("DECORATION"));
        return "decorations/list";
    }
}
