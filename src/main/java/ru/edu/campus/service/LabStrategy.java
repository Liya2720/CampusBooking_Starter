package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public class LabStrategy implements RoomSelectionStrategy {
    @Override
    public boolean isSuitable(Room room, BookingRequest request) {
        return room.type() == RoomType.COMPUTER_CLASS // Проверьте в RoomType, как называется компьютерный класс
                && room.capacity() >= request.attendees();
    }
}