package ru.edu.campus.service;

import ru.edu.campus.model.Booking;

public class FileLogListener implements BookingListener {
    @Override
    public void onBooked(Booking booking) {
        System.out.println("[log] AUDIT: Room " + booking.room().id() + " booked by " + booking.request().organizer());
    }

    @Override
    public void onCancelled(Booking booking) {
        System.out.println("[log] AUDIT: Booking " + booking.id() + " was cancelled");
    }
}