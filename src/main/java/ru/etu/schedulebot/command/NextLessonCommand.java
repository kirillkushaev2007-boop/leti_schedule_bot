package ru.etu.schedulebot.command;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.service.AcademicCalendar;
import ru.etu.schedulebot.service.TimetableService;
import ru.etu.schedulebot.view.ReplyTemplates;

import java.time.LocalTime;

@Component
public class NextLessonCommand extends GroupScopedCommand {

    public NextLessonCommand(TimetableService timetable,
                             AcademicCalendar calendar,
                             ReplyTemplates templates) {
        super(timetable, calendar, templates);
    }

    @Override
    public String trigger() {
        return "/near_lesson";
    }

    @Override
    protected String respond(String group) throws Exception {
        LocalTime now = calendar.currentTime();
        return timetable.sessionsFor(group, calendar.todaySlot(), calendar.currentParity())
                .stream()
                .filter(session -> session.startsAfter(now))
                .findFirst()
                .map(session -> templates.nextSession(group, session))
                .orElseGet(templates::noMoreToday);
    }
}
