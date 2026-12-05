package ru.edu.campus.service;

import ru.edu.campus.model.Booking;

public class ConsoleNotificationListener implements BookingListener {
    @Override
    public void onBooked(Booking booking) {
        System.out.println("[notification] Confirmed " + booking.id() + " for " + booking.request().organizer());
    }

    @Override
    public void onCancelled(Booking booking) {
        System.out.println("[notification] Cancelled " + booking.id());
    }
}