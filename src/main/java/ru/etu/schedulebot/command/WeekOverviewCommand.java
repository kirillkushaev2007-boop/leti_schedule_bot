package ru.etu.schedulebot.command;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.domain.WeekParity;
import ru.etu.schedulebot.service.AcademicCalendar;
import ru.etu.schedulebot.service.TimetableService;
import ru.etu.schedulebot.view.ReplyTemplates;

@Component
public class WeekOverviewCommand extends GroupScopedCommand {

    private static final int DAYS_IN_WEEK = 7;

    public WeekOverviewCommand(TimetableService timetable,
                               AcademicCalendar calendar,
                               ReplyTemplates templates) {
        super(timetable, calendar, templates);
    }

    @Override
    public String trigger() {
        return "/all";
    }

    @Override
    protected String respond(String group) throws Exception {
        WeekParity parity = calendar.currentParity();
        StringBuilder reply = new StringBuilder(templates.weekHeader(group));
        for (int slot = 0; slot < DAYS_IN_WEEK; slot++) {
            reply.append(templates.daySection(slot, timetable.sessionsFor(group, slot, parity)))
                 .append("\n");
        }
        return reply.toString();
    }
}
