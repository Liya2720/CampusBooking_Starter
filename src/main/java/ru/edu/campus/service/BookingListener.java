package ru.edu.campus.service;

import ru.edu.campus.model.Booking;

public interface BookingListener {
    void onBooked(Booking booking);
    void onCancelled(Booking booking);
}