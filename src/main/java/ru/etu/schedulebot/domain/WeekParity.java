package ru.etu.schedulebot.domain;

import java.time.LocalDate;
import java.time.temporal.WeekFields;

public enum WeekParity {
    ODD(1),
    EVEN(2);

    private final int apiCode;

    WeekParity(int apiCode) {
        this.apiCode = apiCode;
    }

    public int apiCode() {
        return apiCode;
    }

    public static WeekParity of(LocalDate date) {
        int isoWeek = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        return isoWeek % 2 == 0 ? EVEN : ODD;
    }
}
