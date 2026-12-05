package ru.edu.campus.service;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ModernScheduleAdapter implements ScheduleProvider {
    private final ModernTimetableApi modernApi;

    public ModernScheduleAdapter(ModernTimetableApi modernApi) {
        this.modernApi = modernApi;
    }

    @Override
    public List<ScheduleSlot> getBusySlots(String roomId, LocalDate date) {
        // Новый API возвращает все слоты на дату, нам нужно отфильтровать по roomId
        return modernApi.occupiedSlots(date).stream()
                .filter(slot -> slot.roomId().equals(roomId))
                .collect(Collectors.toList());
    }
}