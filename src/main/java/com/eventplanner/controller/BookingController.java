package com.eventplanner.controller;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.service.BookingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "bookings/list";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        bookingService.updateStatus(id, status);
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/pay")
    public String payBooking(@PathVariable Long id) {
        bookingService.payBooking(id);
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/delete")
    public String deleteBooking(@PathVariable Long id) {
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
                            HttpSession session) {
        Long userId = session.getAttribute(AuthController.SESSION_USER_ID) instanceof Long uid ? uid : null;
        bookingService.quickBookExact(targetType, targetId, eventName, eventDate, venue, guestCount, paymentPlan, userId);
        return "redirect:/bookings";
    }

    @GetMapping("/live-status")
    @ResponseBody
    public List<Map<String, Object>> liveStatus() {
        return bookingService.findAll().stream()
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
    }
}
