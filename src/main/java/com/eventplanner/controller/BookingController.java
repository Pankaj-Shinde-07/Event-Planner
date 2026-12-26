package com.eventplanner.controller;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(HttpSession session, HttpServletRequest request,
                       RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            return redirectToLogin(session, request, redirectAttributes);
        }
        model.addAttribute("bookings", user.getRole() == UserRole.ADMIN
                ? bookingService.findAll()
                : bookingService.findForUser(user.getId()));
        return "bookings/list";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam BookingStatus status,
                               HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to manage your bookings.");
            return "redirect:/login";
        }
        Booking booking = bookingService.findById(id);
        if (!canAccessBooking(booking, user)) {
            return "redirect:/bookings";
        }
        if (user.getRole() != UserRole.ADMIN && status != BookingStatus.CANCELLED) {
            return "redirect:/bookings";
        }
        bookingService.updateStatus(id, status);
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/pay")
    public String payBooking(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to complete payment.");
            return "redirect:/login";
        }
        Booking booking = bookingService.findById(id);
        if (!canAccessBooking(booking, user)) {
            return "redirect:/bookings";
        }
        bookingService.payBooking(id);
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/delete")
    public String deleteBooking(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to manage your bookings.");
            return "redirect:/login";
        }
        Booking booking = bookingService.findById(id);
        if (!canAccessBooking(booking, user)) {
            return "redirect:/bookings";
        }
        bookingService.deleteBooking(id);
        return "redirect:/bookings";
    }

    @PostMapping("/quick")
    public String quickBook(@RequestParam String targetType,
                            @RequestParam Long targetId,
                            @RequestParam(required = false) String eventName,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
                            @RequestParam String venue,
                            @RequestParam(defaultValue = "25") int guestCount,
                            @RequestParam(defaultValue = "BEFORE_EVENT") PaymentPlan paymentPlan,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            String fallbackTarget = "DECORATION".equalsIgnoreCase(targetType) ? "/decorations" : "/themes";
            session.setAttribute(AuthController.SESSION_REDIRECT_AFTER_LOGIN, fallbackTarget);
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in or create an account to reserve a setup.");
            return "redirect:/login";
        }
        if (user.getRole() != UserRole.CUSTOMER) {
            return "redirect:/";
        }
        bookingService.quickBookExact(targetType, targetId, eventName, eventDate, venue, guestCount, paymentPlan, user.getId());
        return "redirect:/bookings";
    }

    @GetMapping("/live-status")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> liveStatus(HttpSession session) {
        User user = resolveSessionUser(session);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(List.of());
        }
        List<Booking> bookings = user.getRole() == UserRole.ADMIN
                ? bookingService.findAll()
                : bookingService.findForUser(user.getId());
        List<Map<String, Object>> payload = bookings.stream()
                .map(b -> Map.<String, Object>of(
                        "id", b.getId(),
                        "bookingStatus", b.getBookingStatus().name(),
                        "displayStatus", b.getCustomerDisplayStatus(),
                        "paymentStatus", b.getPaymentStatus().name(),
                        "decoratorName", b.getAssignedDecorator() != null ? b.getAssignedDecorator().getFullName() : "Awaiting Assignment",
                        "decoratorSpecialty", b.getAssignedDecorator() != null && b.getAssignedDecorator().getSpecialty() != null ? b.getAssignedDecorator().getSpecialty() : "",
                        "decoratorResponseStatus", b.getDecoratorResponseStatus().name(),
                        "timelineStep", b.getTimelineStep(),
                        "statusNote", b.getStatusNote() != null ? b.getStatusNote() : ""
                ))
                .toList();
        return ResponseEntity.ok(payload);
    }

    private User resolveSessionUser(HttpSession session) {
        Object uid = session.getAttribute(AuthController.SESSION_USER_ID);
        if (uid instanceof Long id) {
            return userRepository.findById(id).orElse(null);
        }
        return null;
    }

    private boolean canAccessBooking(Booking booking, User user) {
        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }
        return booking.getEvent() != null
                && booking.getEvent().getUser() != null
                && booking.getEvent().getUser().getId().equals(user.getId());
    }

    private String redirectToLogin(HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            target = target + "?" + query;
        }
        session.setAttribute(AuthController.SESSION_REDIRECT_AFTER_LOGIN, target);
        redirectAttributes.addFlashAttribute("authInfo", "Please sign in or create an account to view and manage bookings.");
        return "redirect:/login";
    }
}
