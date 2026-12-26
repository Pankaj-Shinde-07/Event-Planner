package com.eventplanner.controller;

import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import com.eventplanner.service.DecorationItemService;
import com.eventplanner.service.EventService;
import com.eventplanner.service.ReviewService;
import com.eventplanner.service.ThemeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    private final EventService eventService;
    private final BookingService bookingService;
    private final ThemeService themeService;
    private final DecorationItemService decorationItemService;
    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public HomeController(EventService eventService, BookingService bookingService,
                          ThemeService themeService, DecorationItemService decorationItemService,
                          ReviewService reviewService, UserRepository userRepository) {
        this.eventService = eventService;
        this.bookingService = bookingService;
        this.themeService = themeService;
        this.decorationItemService = decorationItemService;
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        User current = null;
        if (session.getAttribute(AuthController.SESSION_USER_ID) instanceof Long uid) {
            current = userRepository.findById(uid).orElse(null);
            if (current != null && current.getRole() == UserRole.ADMIN) {
                return "redirect:/admin/dashboard";
            }
        }

        model.addAttribute("themeCount", themeService.findActiveThemes().size());
        model.addAttribute("itemCount", decorationItemService.findActiveItems().size());
        model.addAttribute("reviewsByTheme", reviewService.getReviewsGroupedByTarget("THEME"));
        model.addAttribute("avgRatingByTheme", reviewService.getAverageRatings("THEME"));

        if (current == null) {
            model.addAttribute("eventCount", 0);
            model.addAttribute("bookingCount", 0);
            model.addAttribute("pendingBookingCount", 0);
            model.addAttribute("upcomingEvents", List.of());
            return "index";
        }

        var events = eventService.findForUser(current.getId());
        var bookings = bookingService.findForUser(current.getId());
        var upcomingEvents = events.stream()
                .filter(event -> !event.getEventDate().isBefore(LocalDate.now()))
                .limit(4)
                .toList();
        if (upcomingEvents.isEmpty() && !events.isEmpty()) {
            upcomingEvents = events.stream().limit(4).toList();
        }

        model.addAttribute("eventCount", events.size());
        model.addAttribute("bookingCount", bookings.size());
        model.addAttribute("pendingBookingCount", bookings.stream()
                .filter(booking -> booking.getBookingStatus() == BookingStatus.PENDING).count());
        model.addAttribute("upcomingEvents", upcomingEvents);
        return "index";
    }
}
