package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.TelegramCommand;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile({"dev", "prod"})
@RequiredArgsConstructor
public class TelegramCommandsRegistrar {

    private final TelegramBot bot;
    private final List<TelegramCommand> commands;

    @EventListener(ApplicationReadyEvent.class)
    public void registerCommands() {
        log.info("telegram_commands_register_start");

        try {
            BotCommand[] botCommands = commands.stream()
                    .map(command -> new BotCommand(command.name(), command.description()))
                    .toArray(BotCommand[]::new);

            var response = bot.execute(new SetMyCommands(botCommands));

            if (response == null) {
                log.warn("telegram_commands_register_failed reason=null_response");
                return;
            }

            log.info("telegram_commands_register_done ok={}", response.isOk());
        } catch (Exception e) {
            log.warn("telegram_commands_register_failed", e);
        }
    }
}
