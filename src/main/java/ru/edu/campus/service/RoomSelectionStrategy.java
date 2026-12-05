package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;

public interface RoomSelectionStrategy {
    boolean isSuitable(Room room, BookingRequest request);
}