package ru.etu.schedulebot.domain;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Одно занятие из расписания: время начала и окончания, предмет, аудитория,
 * преподаватель и тип недели. Неизменяемый объект.
 */
public record ClassSession(String startTime,
                           String endTime,
                           String title,
                           String room,
                           String teacher,
                           int weekCode) {

    public boolean hasRoom() {
        return room != null && !room.isEmpty();
    }

    public boolean hasTeacher() {
        return teacher != null && !teacher.isEmpty();
    }

    /** Начинается ли занятие строго позже указанного момента; нечитаемое время считается «не позже». */
    public boolean startsAfter(LocalTime moment) {
        try {
            return LocalTime.parse(startTime).isAfter(moment);
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
