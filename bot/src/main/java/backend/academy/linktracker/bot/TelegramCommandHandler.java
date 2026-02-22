package backend.academy.linktracker.bot;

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

    public void handle(Update update) {
        if (update == null || update.message() == null || update.message().text() == null) {
            return;
        }

        var chatId = update.message().chat().id();
        var text = update.message().text().trim();

        var cmd = text.split("\\s+")[0].split("@")[0];

        log.info("telegram_command_received chatId={} cmd={}", chatId, cmd);

        switch (cmd) {
            case "/start" -> bot.execute(new SendMessage(chatId, TelegramMessages.START));
            case "/help" -> bot.execute(new SendMessage(chatId, TelegramMessages.HELP));
            default -> bot.execute(new SendMessage(chatId, TelegramMessages.UNKNOWN));
        }
    }
}
