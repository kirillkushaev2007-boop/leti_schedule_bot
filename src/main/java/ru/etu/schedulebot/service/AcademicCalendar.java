package ru.etu.schedulebot.service;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.domain.WeekParity;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Календарные вычисления бота: чётность недели, индекс дня в формате API и текущее время.
 * Воскресенье, как и раньше, отображается на индекс 0 (понедельник).
 */
@Component
public class AcademicCalendar {

    private static final int SUNDAY_SLOT = 6;

    private final Clock clock;

    public AcademicCalendar(Clock clock) {
        this.clock = clock;
    }

    public WeekParity currentParity() {
        return WeekParity.of(LocalDate.now(clock));
    }

    public int todaySlot() {
        return slotOf(LocalDate.now(clock));
    }

    public int tomorrowSlot() {
        return slotOf(LocalDate.now(clock).plusDays(1));
    }

    public LocalTime currentTime() {
        return LocalTime.now(clock);
    }

    private static int slotOf(LocalDate date) {
        int slot = date.getDayOfWeek().getValue() - 1;
        return slot == SUNDAY_SLOT ? 0 : slot;
    }
}
