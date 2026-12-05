package ru.edu.campus.service;

import ru.edu.campus.external.ScheduleSlot;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BookingService {
    private final List<Room> rooms;

    private final List<BookingListener> listeners = new ArrayList<>();

    // Метод для добавления нового подписчика
    public void addListener(BookingListener listener) {
        listeners.add(listener);
    }

    // Вместо LegacyTimetableApi теперь используем интерфейс
    private final ScheduleProvider scheduleProvider;

    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    private final Map<EventType, RoomSelectionStrategy> strategies = new HashMap<>();

    // передаем ScheduleProvider
    public BookingService(List<Room> rooms, ScheduleProvider scheduleProvider) {
        this.rooms = List.copyOf(rooms);
        this.scheduleProvider = scheduleProvider;

        strategies.put(EventType.LECTURE, new LectureStrategy());
        strategies.put(EventType.EXAM, new ExamStrategy());
        strategies.put(EventType.LAB, new LabStrategy());
        strategies.put(EventType.HYBRID, new HybridStrategy());
    }

    public Booking book(BookingRequest request) {
        RoomSelectionStrategy strategy = strategies.get(request.type());
        if (strategy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (strategy.isSuitable(room, request) && isFree(room, request)) {
                candidates.add(room);
            }
        }

        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        // Оповещаем всех подписчиков
        for (BookingListener listener : listeners) {
            listener.onBooked(booking);
        }
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                // Оповещаем всех подписчиков
                for (BookingListener listener : listeners) {
                    listener.onCancelled(removed);
                }
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    // 3. ИЗМЕНЕНО: Метод isFree полностью переписан
    private boolean isFree(Room room, BookingRequest request) {
        // Получаем слоты через наш новый интерфейс (адаптер)
        List<ScheduleSlot> busySlots = scheduleProvider.getBusySlots(room.id(), request.date());

        for (ScheduleSlot slot : busySlots) {
            if (overlap(request.start(), request.end(), slot.start(), slot.end())) {
                return false;
            }
        }

        // Проверка внутренних бронирований (без изменений)
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                    current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}