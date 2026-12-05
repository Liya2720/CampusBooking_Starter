package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public class ExamStrategy implements RoomSelectionStrategy {
    @Override
    public boolean isSuitable(Room room, BookingRequest request) {
        return room.type() == RoomType.LECTURE_HALL // Или RoomType.LECTURE_HALL - смотрите RoomType
                && room.capacity() >= (request.attendees() * 2);
    }
}