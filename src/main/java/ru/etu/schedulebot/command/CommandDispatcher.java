package ru.etu.schedulebot.command;

import org.springframework.stereotype.Component;
import ru.etu.schedulebot.view.ReplyTemplates;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Маршрутизатор входящих сообщений: по первому слову находит нужную {@link BotCommand}
 * и превращает любую ошибку выполнения в понятный пользователю ответ.
 */
@Component
public class CommandDispatcher {

    private final Map<String, BotCommand> registry;
    private final ReplyTemplates templates;

    public CommandDispatcher(List<BotCommand> commands, ReplyTemplates templates) {
        this.registry = commands.stream()
                .collect(Collectors.toUnmodifiableMap(BotCommand::trigger, Function.identity()));
        this.templates = templates;
    }

    public String dispatch(String messageText) {
        String[] words = messageText.split("\\s+");
        BotCommand command = registry.get(words[0].toLowerCase());
        if (command == null) {
            return templates.unknownCommand();
        }
        List<String> arguments = Arrays.asList(words).subList(1, words.length);
        try {
            return command.execute(arguments);
        } catch (Exception e) {
            return templates.failure(e.getMessage());
        }
    }
}
