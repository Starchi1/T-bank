package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.external.ExternalUpdate;
import backend.academy.linktracker.scrapper.external.UpdateType;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class UpdateMessageFormatter {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'").withZone(ZoneOffset.UTC);

    public String format(ExternalUpdate update) {
        return ("Новое обновление по отслеживаемой ссылке%n%n"
                        + "Тип: %s%n"
                        + "Заголовок: %s%n"
                        + "Автор: %s%n"
                        + "Время: %s%n"
                        + "Превью: %s%n"
                        + "Ссылка: %s")
                .formatted(
                        typeLabel(update.type()),
                        safe(update.title()),
                        safe(update.author()),
                        FORMATTER.format(update.createdAt()),
                        safe(update.preview()),
                        safe(update.url()));
    }

    private String typeLabel(UpdateType type) {
        return switch (type) {
            case GITHUB_ISSUE -> "GitHub Issue";
            case GITHUB_PULL_REQUEST -> "GitHub Pull Request";
            case STACKOVERFLOW_ANSWER -> "StackOverflow Answer";
            case STACKOVERFLOW_COMMENT -> "StackOverflow Comment";
        };
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
