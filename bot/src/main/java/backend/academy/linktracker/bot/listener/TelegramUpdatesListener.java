package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.TelegramCommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class TelegramUpdatesListener implements UpdatesListener {

    private final TelegramBot bot;
    private final TelegramCommandHandler handler;

    @PostConstruct
    public void start() {
        log.info("telegram_updates_listener_start");
        try {
            bot.setUpdatesListener(this);
            log.info("telegram_updates_listener_started");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start telegram updates listener", e);
        }
    }

    @PreDestroy
    public void stop() {
        log.info("telegram_updates_listener_stop");
        bot.removeGetUpdatesListener();
    }

    @Override
    public int process(List<Update> updates) {
        for (var update : updates) {
            try {
                handler.handle(update);
            } catch (Exception e) {
                log.error("telegram_update_handle_error", e);
            }
        }
        return CONFIRMED_UPDATES_ALL;
    }
}
