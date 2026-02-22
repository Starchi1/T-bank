package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramUpdatesListener implements UpdatesListener {

    private final TelegramBot bot;
    private final TelegramCommandHandler handler;

    @PostConstruct
    public void start() {
        bot.setUpdatesListener(this);
    }

    @PreDestroy
    public void stop() {
        bot.removeGetUpdatesListener();
    }

    @Override
    public int process(List<Update> updates) {
        for (var update : updates) {
            handler.handle(update);
        }
        return CONFIRMED_UPDATES_ALL;
    }
}
