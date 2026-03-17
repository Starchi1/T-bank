package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.TelegramCommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramCommandHandler {

    private final TelegramBot bot;
    private final TelegramCommandDispatcher dispatcher;

    public void handle(Update update) {
        String command = extractCommand(update);
        if (command == null) {
            return;
        }

        var chatId = update.message().chat().id();

        log.info("telegram_command_received chatId={} cmd={}", chatId, command);

        String response = dispatcher.dispatch(command);
        bot.execute(new SendMessage(chatId, response));
    }

    static String extractCommand(Update update) {
        if (update == null || update.message() == null || update.message().text() == null) {
            return null;
        }

        var text = update.message().text().trim();
        if (text.isBlank()) {
            return null;
        }

        return text.split("\\s+")[0].split("@")[0];
    }
}
