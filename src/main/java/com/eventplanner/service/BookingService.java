package com.eventplanner.service;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.PaymentPlan;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    List<Booking> findAll();
    List<Booking> findForUser(Long userId);
    List<Booking> findForDecorator(Long decoratorId);
    Booking findById(Long bookingId);
    Booking requestBooking(Long eventId);
    Booking requestBooking(Long eventId, PaymentPlan paymentPlan);
    Booking quickBookExact(String targetType, Long targetId, String eventName, LocalDate eventDate, String venue, int guestCount, PaymentPlan paymentPlan, Long userId);
    void updateStatus(Long bookingId, BookingStatus nextStatus);
    void payBooking(Long bookingId);
    void deleteBooking(Long bookingId);
    void decoratorRespond(Long bookingId, Long decoratorId, boolean accept);
    void reassignDecorator(Long bookingId, Long decoratorId);
}
