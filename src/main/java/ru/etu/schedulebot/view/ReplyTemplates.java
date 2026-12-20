package ru.etu.schedulebot.view;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.domain.ClassSession;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Единое место для всех пользовательских текстов бота и оформления расписания.
 * Команды не склеивают строки сами, а запрашивают готовые ответы отсюда.
 */
@Component
public class ReplyTemplates {

    private static final List<String> DAY_TITLES = List.of(
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье");

    public String welcome() {
        return """
                👋 Добро пожаловать! Я подскажу расписание занятий в ЛЭТИ.

                Что умею:
                ⏭ /near_lesson 5351 — следующая пара на сегодня
                🌅 /tomorrow 5351 — занятия на завтра
                🗓 /all 5351 — вся неделя целиком

                Вместо 5351 подставьте номер своей группы.""";
    }

    public String unknownCommand() {
        return "🤷 Такой команды я не знаю. Отправьте /start — покажу список доступных.";
    }

    public String groupRequired(String command) {
        return "✏️ Не хватает номера группы. Пример: " + command + " 5351";
    }

    public String groupNotFound(String group) {
        return "🔎 Группа " + group + " в расписании не найдена. Проверьте номер и попробуйте снова.";
    }

    public String failure(String details) {
        return "⚠️ Не получилось связаться с сервисом расписания: " + details;
    }

    public String nextSession(String group, ClassSession session) {
        return "⏭ Следующая пара у группы " + group + ":\n" + describe(session);
    }

    public String noMoreToday() {
        return "🌙 На сегодня занятия закончились.";
    }

    public String tomorrow(String group, List<ClassSession> sessions) {
        return "🌅 Завтра у группы " + group + ":\n" + describeAll(sessions);
    }

    public String freeTomorrow() {
        return "🎉 Завтра занятий нет — можно выдохнуть!";
    }

    public String weekHeader(String group) {
        return "🗓 Неделя группы " + group + "\n";
    }

    public String daySection(int daySlot, List<ClassSession> sessions) {
        String body = sessions.isEmpty() ? "   😴 занятий нет" : describeAll(sessions);
        return "\n📌 " + DAY_TITLES.get(daySlot) + "\n" + body;
    }

    private String describeAll(List<ClassSession> sessions) {
        return sessions.stream()
                .map(this::describe)
                .collect(Collectors.joining("\n"));
    }

    private String describe(ClassSession session) {
        StringBuilder line = new StringBuilder()
                .append("🕘 ").append(session.startTime()).append("–").append(session.endTime())
                .append(" ▸ ").append(session.title()).append("\n");
        line.append("   📍 ").append(session.hasRoom() ? "ауд. " + session.room() : "аудитория не указана");
        if (session.hasTeacher()) {
            line.append("  👤 ").append(session.teacher());
        }
        return line.toString();
    }
}
