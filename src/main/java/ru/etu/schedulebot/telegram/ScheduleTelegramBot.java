package ru.etu.schedulebot.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.etu.schedulebot.command.CommandDispatcher;

/**
 * Адаптер Telegram: принимает входящие сообщения, передаёт текст диспетчеру команд
 * и отправляет полученный ответ обратно в тот же чат.
 */
@Component
public class ScheduleTelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(ScheduleTelegramBot.class);

    private final String username;
    private final String token;
    private final CommandDispatcher dispatcher;

    public ScheduleTelegramBot(@Value("${telegram.bot-name}") String username,
                               @Value("${telegram.token}") String token,
                               CommandDispatcher dispatcher) {
        this.username = username;
        this.token = token;
        this.dispatcher = dispatcher;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        Message incoming = update.getMessage();
        reply(incoming.getChatId(), dispatcher.dispatch(incoming.getText()));
    }

    private void reply(Long chatId, String text) {
        SendMessage outgoing = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        try {
            execute(outgoing);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить сообщение в чат {}: {}", chatId, e.getMessage());
        }
    }
}
