package ru.etu.schedulebot.service;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.domain.ClassSession;
import ru.etu.schedulebot.domain.WeekParity;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Источник данных о расписании: загружает общий JSON с digital.etu.ru,
 * кэширует его на минуту и превращает записи нужной группы в {@link ClassSession}.
 */
@Service
public class TimetableService {

    private static final String SOURCE_URL = "https://digital.etu.ru/api/mobile/schedule";
    private static final int STATUS_OK = 200;
    private static final long CACHE_LIFETIME_MS = 60_000L;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    private JsonObject snapshot;
    private long snapshotTakenAt;

    public boolean hasGroup(String group) throws IOException, InterruptedException {
        return loadSnapshot().has(group);
    }

    public List<ClassSession> sessionsFor(String group, int daySlot, WeekParity parity)
            throws IOException, InterruptedException {
        return Optional.of(loadSnapshot())
                .flatMap(root -> member(root, group))
                .flatMap(groupNode -> member(groupNode, "days"))
                .flatMap(days -> member(days, String.valueOf(daySlot)))
                .map(day -> day.has("lessons") ? day.getAsJsonArray("lessons") : null)
                .map(array -> StreamSupport.stream(array.spliterator(), false)
                        .map(JsonElement::getAsJsonObject)
                        .filter(node -> readInt(node, "week", 1) == parity.apiCode())
                        .map(this::toSession)
                        .toList())
                .orElseGet(List::of);
    }

    private synchronized JsonObject loadSnapshot() throws IOException, InterruptedException {
        long now = System.currentTimeMillis();
        if (snapshot != null && now - snapshotTakenAt < CACHE_LIFETIME_MS) {
            return snapshot;
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(SOURCE_URL))
                .header("User-Agent", "JavaBotApp")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != STATUS_OK) {
            throw new IOException("API вернул код " + response.statusCode());
        }

        snapshot = gson.fromJson(response.body(), JsonObject.class);
        snapshotTakenAt = now;
        return snapshot;
    }

    private ClassSession toSession(JsonObject node) {
        return new ClassSession(
                readText(node, "start_time", ""),
                readText(node, "end_time", ""),
                readText(node, "name", "Без названия"),
                readText(node, "room", ""),
                readText(node, "teacher", ""),
                readInt(node, "week", 1));
    }

    private static Optional<JsonObject> member(JsonObject parent, String key) {
        return parent.has(key) ? Optional.of(parent.getAsJsonObject(key)) : Optional.empty();
    }

    private static String readText(JsonObject node, String key, String fallback) {
        return node.has(key) ? node.get(key).getAsString() : fallback;
    }

    private static int readInt(JsonObject node, String key, int fallback) {
        return node.has(key) ? node.get(key).getAsInt() : fallback;
    }
}
