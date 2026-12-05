package ru.edu.campus.service;

import ru.edu.campus.external.ScheduleSlot;
import java.time.LocalDate;
import java.util.List;

public interface ScheduleProvider {
    // Возвращает список занятых слотов для конкретной комнаты на конкретную дату
    List<ScheduleSlot> getBusySlots(String roomId, LocalDate date);
}