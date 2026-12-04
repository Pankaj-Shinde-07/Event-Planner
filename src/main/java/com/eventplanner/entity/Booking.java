package com.eventplanner.entity;

import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.DecoratorResponseStatus;
import com.eventplanner.entity.enums.PaymentPlan;
import com.eventplanner.entity.enums.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(name = "uk_booking_event", columnNames = "event_id"))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decorator_id")
    private User assignedDecorator;

    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate;

    @Column(name = "base_amount", precision = 10, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "surcharge_amount", precision = 10, scale = 2)
    private BigDecimal surchargeAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_plan", length = 30)
    private PaymentPlan paymentPlan = PaymentPlan.BEFORE_EVENT;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status", nullable = false, length = 30)
    private BookingStatus bookingStatus = BookingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "decorator_response_status", length = 30)
    private DecoratorResponseStatus decoratorResponseStatus = DecoratorResponseStatus.PENDING_ACCEPTANCE;

    @Column(name = "rejected_decorator_ids", length = 500)
    private String rejectedDecoratorIds = "";

    @Column(name = "status_note", length = 500)
    private String statusNote;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Booking() {
    }

    public Booking(Event event, BigDecimal totalAmount) {
        this.event = event;
        this.baseAmount = totalAmount;
        this.surchargeAmount = BigDecimal.ZERO;
        this.totalAmount = totalAmount;
        this.paymentPlan = PaymentPlan.BEFORE_EVENT;
        this.bookingStatus = BookingStatus.PENDING;
        this.paymentStatus = PaymentStatus.PENDING;
        this.decoratorResponseStatus = DecoratorResponseStatus.PENDING_ACCEPTANCE;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        bookingDate = createdAt;
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public boolean hasRejected(Long decoratorId) {
        if (decoratorId == null || rejectedDecoratorIds == null || rejectedDecoratorIds.isBlank()) {
            return false;
        }
        String target = String.valueOf(decoratorId);
        return Arrays.stream(rejectedDecoratorIds.split(","))
                .map(String::trim)
                .anyMatch(target::equals);
    }

    public void addRejectedDecorator(Long decoratorId) {
        if (decoratorId == null || hasRejected(decoratorId)) {
            return;
        }
        if (rejectedDecoratorIds == null || rejectedDecoratorIds.isBlank()) {
            rejectedDecoratorIds = String.valueOf(decoratorId);
        } else {
            rejectedDecoratorIds = rejectedDecoratorIds + "," + decoratorId;
        }
    }

    public String getCustomerDisplayStatus() {
        if (bookingStatus == BookingStatus.PENDING && getDecoratorResponseStatus() == DecoratorResponseStatus.UNASSIGNED) {
            return "No Decorator Available";
        }
        return switch (bookingStatus) {
            case PENDING -> "Under Process";
            case CONFIRMED -> "Confirmed";
            case IN_PROGRESS -> "In Progress";
            case COMPLETED -> "Completed";
            case CANCELLED -> "Cancelled";
        };
    }

    public int getTimelineStep() {
        return switch (bookingStatus) {
            case PENDING -> 1;
            case CONFIRMED -> 2;
            case IN_PROGRESS -> 3;
            case COMPLETED -> 4;
            case CANCELLED -> 0;
        };
    }

    public String getStatusNote() { return statusNote; }
    public void setStatusNote(String statusNote) { this.statusNote = statusNote; }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public User getAssignedDecorator() { return assignedDecorator; }
    public void setAssignedDecorator(User assignedDecorator) { this.assignedDecorator = assignedDecorator; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public BigDecimal getBaseAmount() { return baseAmount != null ? baseAmount : totalAmount; }
    public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
    public BigDecimal getSurchargeAmount() { return surchargeAmount != null ? surchargeAmount : BigDecimal.ZERO; }
    public void setSurchargeAmount(BigDecimal surchargeAmount) { this.surchargeAmount = surchargeAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public PaymentPlan getPaymentPlan() { return paymentPlan != null ? paymentPlan : PaymentPlan.BEFORE_EVENT; }
    public void setPaymentPlan(PaymentPlan paymentPlan) { this.paymentPlan = paymentPlan; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public BookingStatus getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(BookingStatus bookingStatus) { this.bookingStatus = bookingStatus; }
    public DecoratorResponseStatus getDecoratorResponseStatus() {
        return decoratorResponseStatus != null ? decoratorResponseStatus : DecoratorResponseStatus.PENDING_ACCEPTANCE;
    }
    public void setDecoratorResponseStatus(DecoratorResponseStatus decoratorResponseStatus) {
        this.decoratorResponseStatus = decoratorResponseStatus;
    }
    public String getRejectedDecoratorIds() { return rejectedDecoratorIds; }
    public void setRejectedDecoratorIds(String rejectedDecoratorIds) { this.rejectedDecoratorIds = rejectedDecoratorIds; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
