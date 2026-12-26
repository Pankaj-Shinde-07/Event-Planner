package com.eventplanner.controller;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.ContactInquiryRepository;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class RoleDashboardController {

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final ContactInquiryRepository contactInquiryRepository;

    public RoleDashboardController(BookingService bookingService, UserRepository userRepository,
                                   ContactInquiryRepository contactInquiryRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
        this.contactInquiryRepository = contactInquiryRepository;
    }

    @GetMapping("/decorator/dashboard")
    public String decoratorDashboard(HttpSession session, Model model) {
        User current = resolveSessionUser(session);
        if (current == null || (current.getRole() != UserRole.DECORATOR && current.getRole() != UserRole.ADMIN)) {
            return "redirect:/login";
        }
        List<Booking> assigned = current.getRole() == UserRole.ADMIN
                ? bookingService.findAll()
                : bookingService.findForDecorator(current.getId());
        long pendingCount = assigned.stream().filter(b -> b.getBookingStatus() == BookingStatus.PENDING).count();
        long activeCount = assigned.stream().filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED || b.getBookingStatus() == BookingStatus.IN_PROGRESS).count();
        long completedCount = assigned.stream().filter(b -> b.getBookingStatus() == BookingStatus.COMPLETED).count();

        model.addAttribute("assignedBookings", assigned);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("completedCount", completedCount);
        return "decorator/dashboard";
    }

    @PostMapping("/decorator/bookings/{id}/respond")
    public String decoratorRespond(@PathVariable Long id,
                                   @RequestParam boolean accept,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User current = resolveSessionUser(session);
        if (current == null || current.getRole() != UserRole.DECORATOR) {
            return "redirect:/login";
        }
        bookingService.decoratorRespond(id, current.getId(), accept);
        redirectAttributes.addFlashAttribute("dashboardNotice",
                accept ? "Booking #" + id + " accepted! Customer has been notified."
                        : "Booking #" + id + " declined and automatically routed to the next capable decorator.");
        return "redirect:/decorator/dashboard";
    }

    @PostMapping("/decorator/bookings/{id}/status")
    public String decoratorUpdateStatus(@PathVariable Long id,
                                        @RequestParam BookingStatus status,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        User current = resolveSessionUser(session);
        if (current == null || (current.getRole() != UserRole.DECORATOR && current.getRole() != UserRole.ADMIN)) {
            return "redirect:/login";
        }
        Booking booking = bookingService.findById(id);
        if (current.getRole() != UserRole.ADMIN && (booking.getAssignedDecorator() == null
                || !booking.getAssignedDecorator().getId().equals(current.getId())
                || (status != BookingStatus.IN_PROGRESS && status != BookingStatus.COMPLETED))) {
            return "redirect:/decorator/dashboard";
        }
        bookingService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("dashboardNotice", "Booking #" + id + " updated to " + status + ".");
        return "redirect:/decorator/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        User current = resolveSessionUser(session);
        if (current == null || current.getRole() != UserRole.ADMIN) {
            return "redirect:/login";
        }
        List<Booking> allBookings = bookingService.findAll();
        List<User> decorators = userRepository.findByRoleOrderByIdAsc(UserRole.DECORATOR);
        List<User> customers = userRepository.findByRoleOrderByIdAsc(UserRole.CUSTOMER);

        long underProcessCount = allBookings.stream().filter(b -> b.getBookingStatus() == BookingStatus.PENDING).count();
        long confirmedCount = allBookings.stream().filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED || b.getBookingStatus() == BookingStatus.IN_PROGRESS).count();

        model.addAttribute("allBookings", allBookings);
        model.addAttribute("decorators", decorators);
        model.addAttribute("customerCount", customers.size());
        model.addAttribute("underProcessCount", underProcessCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("inquiries", contactInquiryRepository.findAll());
        return "admin/dashboard";
    }

    @PostMapping("/admin/bookings/{id}/assign")
    public String adminAssignDecorator(@PathVariable Long id,
                                       @RequestParam Long decoratorId,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        User current = resolveSessionUser(session);
        if (current == null || current.getRole() != UserRole.ADMIN) {
            return "redirect:/login";
        }
        bookingService.reassignDecorator(id, decoratorId);
        redirectAttributes.addFlashAttribute("dashboardNotice", "Booking #" + id + " assigned to selected decorator.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/bookings/{id}/status")
    public String adminUpdateStatus(@PathVariable Long id,
                                    @RequestParam BookingStatus status,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User current = resolveSessionUser(session);
        if (current == null || current.getRole() != UserRole.ADMIN) {
            return "redirect:/login";
        }
        bookingService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("dashboardNotice", "Booking #" + id + " updated to " + status + ".");
        return "redirect:/admin/dashboard";
    }

    private User resolveSessionUser(HttpSession session) {
        Object uid = session.getAttribute(AuthController.SESSION_USER_ID);
        if (uid instanceof Long id) {
            return userRepository.findById(id).orElse(null);
        }
        return null;
    }
}
