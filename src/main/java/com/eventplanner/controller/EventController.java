package com.eventplanner.controller;

import com.eventplanner.dto.EventForm;
import com.eventplanner.entity.Event;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import com.eventplanner.service.DecorationItemService;
import com.eventplanner.service.EventService;
import com.eventplanner.service.ReviewService;
import com.eventplanner.service.ThemeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final ThemeService themeService;
    private final DecorationItemService decorationItemService;
    private final BookingService bookingService;
    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public EventController(EventService eventService, ThemeService themeService,
                           DecorationItemService decorationItemService, BookingService bookingService,
                           ReviewService reviewService, UserRepository userRepository) {
        this.eventService = eventService;
        this.themeService = themeService;
        this.decorationItemService = decorationItemService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(HttpSession session, HttpServletRequest request,
                       RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            return redirectToLogin(session, request, redirectAttributes);
        }
        model.addAttribute("events", user.getRole() == UserRole.ADMIN
                ? eventService.findAll()
                : eventService.findForUser(user.getId()));
        return "events/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long themeId,
                             @RequestParam(required = false) String eventType,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
                             @RequestParam(required = false) String venue,
                             HttpSession session, HttpServletRequest request,
                             RedirectAttributes redirectAttributes, Model model) {
        if (resolveSessionUser(session) == null) {
            return redirectToLogin(session, request, redirectAttributes);
        }
        EventForm eventForm = new EventForm();
        eventForm.setThemeId(themeId);
        if (eventType != null && !eventType.isBlank()) {
            eventForm.setEventType(eventType.trim());
        }
        if (eventDate != null) {
            eventForm.setEventDate(eventDate);
        }
        if (venue != null && !venue.isBlank()) {
            eventForm.setVenue(venue.trim());
        }
        model.addAttribute("eventForm", eventForm);
        model.addAttribute("pageTitle", "Create an event");
        model.addAttribute("formAction", "/events");
        addThemes(model);
        return "events/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("eventForm") EventForm eventForm,
                         BindingResult bindingResult, HttpSession session,
                         RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in or create an account to plan an event.");
            return "redirect:/login";
        }
        if (user.getRole() != UserRole.CUSTOMER) {
            return "redirect:/";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Create an event");
            model.addAttribute("formAction", "/events");
            addThemes(model);
            return "events/form";
        }
        var event = eventService.create(eventForm, user.getId());
        return "redirect:/events/" + event.getId();
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, HttpSession session, HttpServletRequest request,
                          RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            return redirectToLogin(session, request, redirectAttributes);
        }
        Event event = eventService.findWithDetails(id);
        if (!canAccessEvent(event, user)) {
            return "redirect:/events";
        }
        model.addAttribute("event", event);
        model.addAttribute("items", decorationItemService.findActiveItems());
        model.addAttribute("avgRatingByItem", reviewService.getAverageRatings("DECORATION"));
        model.addAttribute("reviewsByItem", reviewService.getReviewsGroupedByTarget("DECORATION"));
        return "events/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, HttpServletRequest request,
                           RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            return redirectToLogin(session, request, redirectAttributes);
        }
        var event = eventService.findWithDetails(id);
        if (!canManageEvent(event, user)) {
            return "redirect:/events";
        }
        model.addAttribute("eventForm", EventForm.from(event));
        model.addAttribute("pageTitle", "Edit event");
        model.addAttribute("formAction", "/events/" + id + "/edit");
        model.addAttribute("event", event);
        addThemes(model);
        return "events/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("eventForm") EventForm eventForm,
                         BindingResult bindingResult, HttpSession session,
                         RedirectAttributes redirectAttributes, Model model) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to update an event.");
            return "redirect:/login";
        }
        Event existing = eventService.findWithDetails(id);
        if (!canManageEvent(existing, user)) {
            return "redirect:/events";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit event");
            model.addAttribute("formAction", "/events/" + id + "/edit");
            model.addAttribute("event", existing);
            addThemes(model);
            return "events/form";
        }
        eventService.update(id, eventForm);
        return "redirect:/events/" + id;
    }

    @PostMapping("/{id}/decorations")
    public String addDecoration(@PathVariable Long id, @RequestParam Long itemId,
                                @RequestParam(defaultValue = "1") int quantity,
                                HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to customize decorations.");
            return "redirect:/login";
        }
        if (!canManageEvent(eventService.findWithDetails(id), user)) {
            return "redirect:/events";
        }
        eventService.addDecoration(id, itemId, quantity);
        return "redirect:/events/" + id;
    }

    @PostMapping("/{id}/decorations/{decorationId}/remove")
    public String removeDecoration(@PathVariable Long id, @PathVariable Long decorationId,
                                   HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to modify decorations.");
            return "redirect:/login";
        }
        if (!canManageEvent(eventService.findWithDetails(id), user)) {
            return "redirect:/events";
        }
        eventService.removeDecoration(id, decorationId);
        return "redirect:/events/" + id;
    }

    @PostMapping("/{id}/booking")
    public String requestBooking(@PathVariable Long id,
                                 @RequestParam(defaultValue = "BEFORE_EVENT") PaymentPlan paymentPlan,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in or create an account to confirm your booking.");
            return "redirect:/login";
        }
        if (!canManageEvent(eventService.findWithDetails(id), user)) {
            return "redirect:/events";
        }
        try {
            bookingService.requestBooking(id, paymentPlan);
            return "redirect:/bookings";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("bookingError", ex.getMessage());
            return "redirect:/events/" + id;
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = resolveSessionUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("authInfo", "Please sign in to delete an event draft.");
            return "redirect:/login";
        }
        if (!canManageEvent(eventService.findWithDetails(id), user)) {
            return "redirect:/events";
        }
        eventService.delete(id);
        return "redirect:/events";
    }

    private User resolveSessionUser(HttpSession session) {
        Object uid = session.getAttribute(AuthController.SESSION_USER_ID);
        if (uid instanceof Long id) {
            return userRepository.findById(id).orElse(null);
        }
        return null;
    }

    private boolean canManageEvent(Event event, User user) {
        return user.getRole() == UserRole.ADMIN
                || (user.getRole() == UserRole.CUSTOMER && event.getUser() != null
                && event.getUser().getId().equals(user.getId()));
    }

    private boolean canAccessEvent(Event event, User user) {
        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }
        if (user.getRole() == UserRole.DECORATOR && event.getBooking() != null
                && event.getBooking().getAssignedDecorator() != null
                && event.getBooking().getAssignedDecorator().getId().equals(user.getId())) {
            return true;
        }
        return event.getUser() != null && event.getUser().getId().equals(user.getId());
    }

    private String redirectToLogin(HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            target = target + "?" + query;
        }
        session.setAttribute(AuthController.SESSION_REDIRECT_AFTER_LOGIN, target);
        redirectAttributes.addFlashAttribute("authInfo", "Please sign in or create an account to plan events and make bookings.");
        return "redirect:/login";
    }

    private void addThemes(Model model) {
        model.addAttribute("themes", themeService.findActiveThemes());
    }
}
