package ru.etu.schedulebot.command;

import ru.etu.schedulebot.service.AcademicCalendar;
import ru.etu.schedulebot.service.TimetableService;
import ru.etu.schedulebot.view.ReplyTemplates;

import java.util.List;

/**
 * Основа для команд, которым нужен номер группы: проверяет аргумент и существование
 * группы, после чего передаёт управление {@link #respond(String)} (шаблонный метод).
 */
abstract class GroupScopedCommand implements BotCommand {

    protected final TimetableService timetable;
    protected final AcademicCalendar calendar;
    protected final ReplyTemplates templates;

    protected GroupScopedCommand(TimetableService timetable,
                                 AcademicCalendar calendar,
                                 ReplyTemplates templates) {
        this.timetable = timetable;
        this.calendar = calendar;
        this.templates = templates;
    }

    @Override
    public final String execute(List<String> arguments) throws Exception {
        if (arguments.isEmpty()) {
            return templates.groupRequired(trigger());
        }
        String group = arguments.get(0);
        if (!timetable.hasGroup(group)) {
            return templates.groupNotFound(group);
        }
        return respond(group);
    }

    protected abstract String respond(String group) throws Exception;
}
