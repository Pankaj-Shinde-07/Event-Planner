package com.eventplanner.service.impl;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.DecorationItem;
import com.eventplanner.entity.Event;
import com.eventplanner.entity.EventDecoration;
import com.eventplanner.entity.Theme;
import com.eventplanner.entity.User;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.DecoratorResponseStatus;
import com.eventplanner.entity.enums.EventStatus;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.entity.enums.PaymentStatus;
import com.eventplanner.entity.enums.UserRole;
import com.eventplanner.exception.ResourceNotFoundException;
import com.eventplanner.repository.BookingRepository;
import com.eventplanner.repository.DecorationItemRepository;
import com.eventplanner.repository.EventRepository;
import com.eventplanner.repository.ThemeRepository;
import com.eventplanner.repository.UserRepository;
import com.eventplanner.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private static final BigDecimal POST_PAYMENT_SURCHARGE_RATE = new BigDecimal("0.07");

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final ThemeRepository themeRepository;
    private final DecorationItemRepository decorationItemRepository;

    public BookingServiceImpl(BookingRepository bookingRepository, EventRepository eventRepository,
                              UserRepository userRepository, ThemeRepository themeRepository,
                              DecorationItemRepository decorationItemRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.themeRepository = themeRepository;
        this.decorationItemRepository = decorationItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAllForList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findForUser(Long userId) {
        return bookingRepository.findByUserIdForList(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findForDecorator(Long decoratorId) {
        return bookingRepository.findByDecoratorIdForList(decoratorId);
    }

    @Override
    @Transactional(readOnly = true)
    public Booking findById(Long bookingId) {
        return bookingRepository.findWithEventAndUserById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
    }

    @Override
    public Booking requestBooking(Long eventId, PaymentPlan paymentPlan) {
        eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("That event could not be found."));
        Event event = eventRepository.findWithDetailsById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("That event could not be found."));
        if (event.getBooking() != null || bookingRepository.findByEventId(eventId).isPresent()) {
            throw new IllegalStateException("A booking request already exists for this event.");
        }
        if (event.getDecorations().isEmpty()) {
            throw new IllegalArgumentException("Add at least one decoration item before requesting a booking.");
        }
        if (event.getBudget() == null || event.getBudget().compareTo(new BigDecimal("500.00")) < 0) {
            throw new IllegalArgumentException("Your event budget must be at least ₹500 before booking. Please edit your event details.");
        }
        if (event.getEventDate() != null && event.getEventDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("The event date is in the past. Please update your event date before booking.");
        }
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new IllegalStateException("This event is not open for a booking request.");
        }

        PaymentPlan plan = paymentPlan != null ? paymentPlan : PaymentPlan.BEFORE_EVENT;
        BigDecimal baseAmount = event.getDecorations().stream()
                .map(EventDecoration::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal surcharge = plan == PaymentPlan.POST_EVENT
                ? baseAmount.multiply(POST_PAYMENT_SURCHARGE_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal total = baseAmount.add(surcharge);

        Booking booking = new Booking(event, total);
        booking.setBaseAmount(baseAmount);
        booking.setSurchargeAmount(surcharge);
        booking.setPaymentPlan(plan);

        allocateNextDecorator(booking);

        event.setBooking(booking);
        event.setStatus(EventStatus.REQUESTED);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking quickBookExact(String targetType, Long targetId, String eventName, LocalDate eventDate,
                                  String venue, int guestCount, PaymentPlan paymentPlan, Long userId) {
        if (eventDate == null || eventDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Please choose today or a future event date.");
        }
        if (venue == null || venue.trim().length() < 2) {
            throw new IllegalArgumentException("Please enter your venue or city.");
        }
        if (userId == null) {
            throw new IllegalStateException("Please sign in to make a booking.");
        }
        if (!"THEME".equalsIgnoreCase(targetType) && !"DECORATION".equalsIgnoreCase(targetType)) {
            throw new IllegalArgumentException("Choose a valid package type.");
        }
        int guests = Math.max(1, Math.min(5000, guestCount));
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Your account could not be found. Please sign in again."));
        if (owner.getRole() != UserRole.CUSTOMER) {
            throw new IllegalStateException("Only customers can reserve packages.");
        }

        Event event = new Event();
        event.setUser(owner);
        event.setEventDate(eventDate);
        event.setVenue(venue.trim());
        event.setGuestCount(guests);
        event.setStatus(EventStatus.REQUESTED);

        BigDecimal baseAmount;
        if ("DECORATION".equalsIgnoreCase(targetType)) {
            DecorationItem item = decorationItemRepository.findById(targetId)
                    .orElseThrow(() -> new ResourceNotFoundException("Decoration item not found."));
            if (!item.isActive()) {
                throw new IllegalArgumentException("This decoration is no longer available.");
            }
            event.setEventType("Decoration Package");
            event.setEventName((eventName != null && !eventName.isBlank()) ? eventName.trim() : item.getItemName() + " Setup");
            event.addDecoration(new EventDecoration(item, 1, item.getPrice()));
            baseAmount = item.getPrice();
        } else {
            Theme theme = themeRepository.findById(targetId)
                    .orElseThrow(() -> new ResourceNotFoundException("Theme package not found."));
            if (!theme.isActive()) {
                throw new IllegalArgumentException("This collection is no longer available.");
            }
            event.setTheme(theme);
            event.setEventType(theme.getThemeName());
            event.setEventName((eventName != null && !eventName.isBlank()) ? eventName.trim() : theme.getThemeName() + " Celebration");
            baseAmount = theme.getBasePrice();
        }
        event.setBudget(baseAmount);
        eventRepository.save(event);

        PaymentPlan plan = paymentPlan != null ? paymentPlan : PaymentPlan.BEFORE_EVENT;
        BigDecimal surcharge = plan == PaymentPlan.POST_EVENT
                ? baseAmount.multiply(POST_PAYMENT_SURCHARGE_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal total = baseAmount.add(surcharge);

        Booking booking = new Booking(event, total);
        booking.setBaseAmount(baseAmount);
        booking.setSurchargeAmount(surcharge);
        booking.setPaymentPlan(plan);
        allocateNextDecorator(booking);
        event.setBooking(booking);
        return bookingRepository.save(booking);
    }

    @Override
    public void updateStatus(Long bookingId, BookingStatus nextStatus) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
        BookingStatus current = booking.getBookingStatus();
        if (!isAllowedTransition(current, nextStatus)) {
            throw new IllegalArgumentException("That booking status change is not allowed.");
        }
        if (nextStatus == BookingStatus.CANCELLED && booking.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Paid bookings require a refund before cancellation.");
        }

        booking.setBookingStatus(nextStatus);
        String decName = booking.getAssignedDecorator() != null ? booking.getAssignedDecorator().getFullName() : "Assigned Stylist";
        if (nextStatus == BookingStatus.CONFIRMED) {
            booking.setDecoratorResponseStatus(DecoratorResponseStatus.ACCEPTED);
            booking.setStatusNote("Confirmed by " + decName + " — setup scheduled.");
        } else if (nextStatus == BookingStatus.IN_PROGRESS) {
            booking.setStatusNote("Setup in progress by " + decName + ".");
        } else if (nextStatus == BookingStatus.COMPLETED) {
            booking.setStatusNote("Celebration setup completed by " + decName + ".");
        } else if (nextStatus == BookingStatus.CANCELLED) {
            booking.setStatusNote("Booking cancelled.");
        }
        Event event = booking.getEvent();
        event.setStatus(switch (nextStatus) {
            case CONFIRMED -> EventStatus.BOOKED;
            case IN_PROGRESS -> EventStatus.IN_PROGRESS;
            case COMPLETED -> EventStatus.COMPLETED;
            case CANCELLED -> EventStatus.CANCELLED;
            case PENDING -> EventStatus.REQUESTED;
        });
        bookingRepository.save(booking);
    }

    @Override
    public void payBooking(Long bookingId) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot pay for a cancelled booking.");
        }
        booking.setPaymentStatus(PaymentStatus.PAID);
        bookingRepository.save(booking);
    }

    @Override
    public void deleteBooking(Long bookingId) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
        if (booking.getPaymentStatus() == PaymentStatus.PAID
                || (booking.getBookingStatus() != BookingStatus.PENDING
                && booking.getBookingStatus() != BookingStatus.CANCELLED)) {
            throw new IllegalStateException("Only unpaid pending or cancelled bookings can be deleted.");
        }
        Event event = booking.getEvent();
        if (event != null) {
            event.setBooking(null);
            event.setStatus(EventStatus.DRAFT);
            eventRepository.save(event);
        }
        bookingRepository.delete(booking);
    }

    @Override
    public void decoratorRespond(Long bookingId, Long decoratorId, boolean accept) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
        if (booking.getAssignedDecorator() == null || !booking.getAssignedDecorator().getId().equals(decoratorId)) {
            throw new IllegalStateException("This booking is not currently assigned to you.");
        }
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("This booking has already been processed.");
        }

        if (accept) {
            booking.setDecoratorResponseStatus(DecoratorResponseStatus.ACCEPTED);
            booking.setBookingStatus(BookingStatus.CONFIRMED);
            booking.getEvent().setStatus(EventStatus.BOOKED);
            booking.setStatusNote("Accepted by " + booking.getAssignedDecorator().getFullName() + " — your event is confirmed!");
        } else {
            booking.addRejectedDecorator(decoratorId);
            allocateNextDecorator(booking);
        }
        bookingRepository.save(booking);
    }

    @Override
    public void reassignDecorator(Long bookingId, Long decoratorId) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("That booking could not be found."));
        if (booking.getBookingStatus() == BookingStatus.COMPLETED || booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Completed or cancelled bookings cannot be reassigned.");
        }
        User decorator = userRepository.findById(decoratorId)
                .orElseThrow(() -> new ResourceNotFoundException("Decorator account not found."));
        if (decorator.getRole() != UserRole.DECORATOR) {
            throw new IllegalArgumentException("Selected user is not a decorator.");
        }
        booking.setAssignedDecorator(decorator);
        booking.setDecoratorResponseStatus(
                booking.getBookingStatus() == BookingStatus.PENDING
                        ? DecoratorResponseStatus.PENDING_ACCEPTANCE
                        : DecoratorResponseStatus.ACCEPTED
        );
        bookingRepository.save(booking);
    }

    private void allocateNextDecorator(Booking booking) {
        List<User> decorators = userRepository.findByRoleOrderByIdAsc(UserRole.DECORATOR);
        User nextCapable = decorators.stream()
                .filter(d -> !booking.hasRejected(d.getId()))
                .findFirst()
                .orElse(null);

        if (nextCapable != null) {
            booking.setAssignedDecorator(nextCapable);
            booking.setDecoratorResponseStatus(DecoratorResponseStatus.PENDING_ACCEPTANCE);
            boolean wasReallocated = booking.getRejectedDecoratorIds() != null && !booking.getRejectedDecoratorIds().isBlank();
            booking.setStatusNote(wasReallocated
                    ? "Re-allocated to " + nextCapable.getFullName() + " — awaiting stylist confirmation."
                    : "Allocated to " + nextCapable.getFullName() + " — awaiting stylist confirmation.");
        } else {
            booking.setAssignedDecorator(null);
            booking.setDecoratorResponseStatus(DecoratorResponseStatus.UNASSIGNED);
            booking.setStatusNote("No decorator is currently available. Admin has been notified to assign a specialist.");
        }
    }

    private boolean isAllowedTransition(BookingStatus current, BookingStatus next) {
        return switch (current) {
            case PENDING -> next == BookingStatus.CONFIRMED || next == BookingStatus.CANCELLED;
            case CONFIRMED -> next == BookingStatus.IN_PROGRESS || next == BookingStatus.CANCELLED;
            case IN_PROGRESS -> next == BookingStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
