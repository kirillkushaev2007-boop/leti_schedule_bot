package ru.etu.schedulebot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.etu.schedulebot.telegram.ScheduleTelegramBot;

import java.time.Clock;

/**
 * Конфигурация инфраструктуры: регистрация бота в Telegram и системные часы.
 */
@Configuration
public class BotRegistrationConfig {

    @Bean
    public TelegramBotsApi telegramBotsApi(ScheduleTelegramBot bot) throws TelegramApiException {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(bot);
        return botsApi;
    }

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
