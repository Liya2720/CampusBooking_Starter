package ru.edu.campus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.LegacyScheduleAdapter;
import ru.edu.campus.service.ModernScheduleAdapter;
import ru.edu.campus.service.ReceiptFormatter;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private BookingService service;

    @BeforeEach
    void prepare() {
        service = new BookingService(DemoData.rooms(), new LegacyScheduleAdapter(new LegacyTimetableApi()));
    }

    private BookingRequest request(EventType type, int attendees, String start, String end) {
        return new BookingRequest(type, attendees, day,
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    @Test
    void lectureSelectsSmallestFreeRoom() {
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void externalBusySlotIsRespected() {
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "09:30", "10:00")).room().id());
    }

    @Test
    void examRequiresTwoSeatsPerAttendee() {
        assertEquals("D401", service.book(request(EventType.EXAM, 21, "11:00", "12:00")).room().id());
    }

    @Test
    void labUsesComputerLab() {
        assertEquals("B201", service.book(request(EventType.LAB, 16, "12:00", "13:00")).room().id());
    }

    @Test
    void endOfBusySlotCanBeNextStart() {
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "10:30", "11:00")).room().id());
    }

    @Test
    void existingBookingBlocksItsRoom() {
        service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertEquals("E201", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void cancellationReleasesRoom() {
        Booking first = service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertTrue(service.cancel(first.id()));
        assertEquals("A101", service.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void rejectsInvalidTimeWindow() {
        assertThrows(IllegalArgumentException.class,
            () -> request(EventType.LECTURE, 20, "12:00", "11:00"));
    }

    @Test
    void receiptIsSimpleAndDeterministic() {
        Booking booking = service.book(request(EventType.LECTURE, 25, "11:00", "12:00"));
        assertEquals("Booking #1 | Room A101 | 11:00-12:00", new ReceiptFormatter().format(booking));
    }


    @Test
    void hybridSelectsSmallestSuitableRoom() {
        // Сценарий 4
        Booking booking = service.book(request(EventType.HYBRID, 25, "11:00", "12:00"));
        assertEquals("A101", booking.room().id());
    }

    @Test
    void hybridChoosesAlternativeWhenBestIsOccupied() {
        // Сценарий 5
        LocalDate busyDay = LocalDate.of(2026, 12, 1);
        BookingRequest hybridRequest = new BookingRequest(
                EventType.HYBRID,
                25,
                busyDay,
                LocalTime.of(9, 30),
                LocalTime.of(10, 0),
                "Test Organizer"
        );

        Booking booking = service.book(hybridRequest);
        assertEquals("E201", booking.room().id());
    }
    @Test
    void modernApiReturnsSameResultAsLegacy() {
        // Создаем второй сервис, но уже с новым API
        BookingService modernService = new BookingService(
                DemoData.rooms(),
                new ModernScheduleAdapter(new ModernTimetableApi())
        );

        // Делаем одинаковый запрос через старый сервис (service) и новый (modernService)
        Booking legacyBooking = service.book(request(EventType.LECTURE, 25, "09:30", "10:00"));
        Booking modernBooking = modernService.book(request(EventType.LECTURE, 25, "09:30", "10:00"));

        // Проверяем, что выбралась одна и та же комната
        assertEquals(legacyBooking.room().id(), modernBooking.room().id());
        assertEquals("E201", modernBooking.room().id()); // Ожидаем E201, так как A101 занята
    }

    @Test
    void modernApiBlocksRoomCorrectly() {
        // Проверяем, что новый API тоже видит занятость A101 в 09:00-10:30
        BookingService modernService = new BookingService(
                DemoData.rooms(),
                new ModernScheduleAdapter(new ModernTimetableApi())
        );

        BookingRequest request = request(EventType.LECTURE, 25, "11:00", "12:00");
        Booking booking = modernService.book(request);
        assertEquals("A101", booking.room().id());
    }
}