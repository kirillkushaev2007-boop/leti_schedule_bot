package ru.etu.schedulebot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения: запускает Spring-контекст и вместе с ним Telegram-бота.
 */
@SpringBootApplication
public class ScheduleBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScheduleBotApplication.class, args);
    }
}
