package com.eventplanner.service;

import com.eventplanner.entity.Booking;
import com.eventplanner.entity.enums.BookingStatus;
import com.eventplanner.entity.enums.PaymentPlan;

import java.util.List;

public interface BookingService {
    List<Booking> findAll();
    List<Booking> findForDecorator(Long decoratorId);
    Booking requestBooking(Long eventId);
    Booking requestBooking(Long eventId, PaymentPlan paymentPlan);
    void updateStatus(Long bookingId, BookingStatus nextStatus);
    void payBooking(Long bookingId);
    void decoratorRespond(Long bookingId, Long decoratorId, boolean accept);
    void reassignDecorator(Long bookingId, Long decoratorId);
}
