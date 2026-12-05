package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public class LectureStrategy implements RoomSelectionStrategy {
    @Override
    public boolean isSuitable(Room room, BookingRequest request) {
        return room.type() == RoomType.LECTURE_HALL // Проверьте в RoomType, как точно называется лекционная аудитория
                && room.projector()
                && room.capacity() >= request.attendees();
    }
}