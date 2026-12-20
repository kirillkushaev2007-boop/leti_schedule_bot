package ru.etu.schedulebot.command;

import java.util.List;

/**
 * Контракт команды бота (паттерн «Команда»). Каждая реализация отвечает за одну
 * текстовую команду и регистрируется в {@link CommandDispatcher} автоматически.
 */
public interface BotCommand {

    /** Текст команды в нижнем регистре, например {@code /tomorrow}. */
    String trigger();

    /** Выполняет команду; {@code arguments} — слова после самой команды. */
    String execute(List<String> arguments) throws Exception;
}
