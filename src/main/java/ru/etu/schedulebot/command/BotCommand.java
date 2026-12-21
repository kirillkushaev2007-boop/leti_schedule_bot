package ru.etu.schedulebot.command;

import java.util.List;


public interface BotCommand {

    String trigger();

    String execute(List<String> arguments) throws Exception;
}
