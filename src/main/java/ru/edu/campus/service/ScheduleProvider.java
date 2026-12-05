package ru.edu.campus.service;

import ru.edu.campus.external.ScheduleSlot;
import java.time.LocalDate;
import java.util.List;

public interface ScheduleProvider {
    //Список занятых слотов
    List<ScheduleSlot> getBusySlots(String roomId, LocalDate date);
}