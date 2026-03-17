package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.TelegramCommand;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.List;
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
    private final List<TelegramCommand> commands;

    @PostConstruct
    public void registerCommands() {
        log.info("telegram_commands_register_start");

        BotCommand[] botCommands = commands.stream()
                .map(command -> new BotCommand(command.name(), command.description()))
                .toArray(BotCommand[]::new);

        var response = bot.execute(new SetMyCommands(botCommands));

        log.info("telegram_commands_register_done ok={}", response != null && response.isOk());
    }
}
