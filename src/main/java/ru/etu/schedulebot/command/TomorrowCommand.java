package ru.etu.schedulebot.command;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.domain.ClassSession;
import ru.etu.schedulebot.service.AcademicCalendar;
import ru.etu.schedulebot.service.TimetableService;
import ru.etu.schedulebot.view.ReplyTemplates;

import java.util.List;

@Component
public class TomorrowCommand extends GroupScopedCommand {

    public TomorrowCommand(TimetableService timetable,
                           AcademicCalendar calendar,
                           ReplyTemplates templates) {
        super(timetable, calendar, templates);
    }

    @Override
    public String trigger() {
        return "/tomorrow";
    }

    @Override
    protected String respond(String group) throws Exception {
        List<ClassSession> sessions =
                timetable.sessionsFor(group, calendar.tomorrowSlot(), calendar.currentParity());
        return sessions.isEmpty()
                ? templates.freeTomorrow()
                : templates.tomorrow(group, sessions);
    }
}
