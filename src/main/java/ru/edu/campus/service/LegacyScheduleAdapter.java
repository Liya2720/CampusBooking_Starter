package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ScheduleSlot;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LegacyScheduleAdapter implements ScheduleProvider {
    private final LegacyTimetableApi legacyApi;

    public LegacyScheduleAdapter(LegacyTimetableApi legacyApi) {
        this.legacyApi = legacyApi;
    }

    @Override
    public List<ScheduleSlot> getBusySlots(String roomId, LocalDate date) {
        List<ScheduleSlot> slots = new ArrayList<>();
        // Старый API принимает дату строкой
        Map<String, String> busyMap = legacyApi.loadBusyHours(date.toString());
        String busyStr = busyMap.getOrDefault(roomId, "");

        if (!busyStr.isBlank()) {
            for (String interval : busyStr.split(";")) {
                String[] parts = interval.trim().split("-");
                LocalTime start = LocalTime.parse(parts[0]);
                LocalTime end = LocalTime.parse(parts[1]);
                slots.add(new ScheduleSlot(roomId, date, start, end));
            }
        }
        return slots;
    }
}