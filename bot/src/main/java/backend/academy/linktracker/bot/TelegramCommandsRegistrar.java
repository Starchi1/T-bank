package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class TelegramCommandsRegistrar {

    private final TelegramBot bot;

    @PostConstruct
    public void registerCommands() {
        log.info("telegram_commands_register_start");

        var request = new SetMyCommands(
                new BotCommand("/start", "Начало работы"),
                new BotCommand("/help", "Список команд"),
                new BotCommand("/track", "Начать отслеживание ссылки"),
                new BotCommand("/untrack", "Прекратить отслеживание ссылки"),
                new BotCommand("/list", "Список отслеживаемых ссылок"),
                new BotCommand("/cancel", "Отменить текущий диалог"));

        try {
            var response = bot.execute(request);
            log.info("telegram_commands_register_done ok={}", response != null && response.isOk());
        } catch (Exception e) {
            log.warn("telegram_commands_register_failed (ignored)", e);
        }
    }
}
