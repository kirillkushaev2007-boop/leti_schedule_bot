package ru.etu.schedulebot.command;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.view.ReplyTemplates;

import java.util.List;

@Component
public class StartCommand implements BotCommand {

    private final ReplyTemplates templates;

    public StartCommand(ReplyTemplates templates) {
        this.templates = templates;
    }

    @Override
    public String trigger() {
        return "/start";
    }

    @Override
    public String execute(List<String> arguments) {
        return templates.welcome();
    }
}
