package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.TelegramBot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfiguration {

    @Bean
    public TelegramBot telegramBot(TelegramProperties properties) {
        String apiUrl = normalizeApiUrl(properties.getUrl());

        var builder = new TelegramBot.Builder(properties.getToken())
                .apiUrl(apiUrl)
                .updateListenerSleep(properties.getUpdateListenerSleep().toMillis());

        if (properties.isDebug()) {
            builder.debug();
        }

        return builder.build();
    }

    private static String normalizeApiUrl(String url) {
        String normalized = (url == null) ? "" : url.trim();

        if (normalized.isBlank()) {
            return "https://api.telegram.org/bot";
        }

        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "http://" + normalized;
        }

        normalized = stripTrailingSlashes(normalized);

        if (!normalized.endsWith("/bot")) {
            normalized = normalized + "/bot";
        }

        return normalized;
    }

    private static String stripTrailingSlashes(String s) {
        String out = s;
        while (out.endsWith("/")) {
            out = out.substring(0, out.length() - 1);
        }
        return out;
    }
}
