package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramCommandHandler {

    private final TelegramBot bot;

    public void handle(Update update) {
        if (update.message() == null || update.message().text() == null) return;

        var chatId = update.message().chat().id();
        var text = update.message().text().trim();
        var cmd = text.split("\\s+")[0].split("@")[0];

        switch (cmd) {
            case "/start" ->
                bot.execute(new SendMessage(
                        chatId, "Привет! Я LinkTracker Bot.\nНапиши /help чтобы увидеть список команд."));
            case "/help" ->
                bot.execute(new SendMessage(chatId, "Доступные команды:\n" + "/start — начать\n" + "/help — помощь"));
            default -> bot.execute(new SendMessage(chatId, "Не понял команду. Попробуй /help"));
        }
    }
}
