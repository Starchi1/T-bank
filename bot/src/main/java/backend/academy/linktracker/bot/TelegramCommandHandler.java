package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.TelegramCommandDispatcher;
import backend.academy.linktracker.bot.dialog.TrackDialogHandler;
import backend.academy.linktracker.bot.service.TelegramMessageSender;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramCommandHandler {

    private final TelegramMessageSender telegramMessageSender;
    private final TelegramCommandDispatcher dispatcher;
    private final TrackDialogHandler trackDialogHandler;

    public void handle(Update update) {
        String text = extractText(update);
        if (text == null) {
            return;
        }

        long chatId = update.message().chat().id();

        if (isCommand(text)) {
            String commandName = extractCommandName(text);

            if (trackDialogHandler.hasActiveDialog(chatId) && !"/cancel".equals(commandName)) {
                trackDialogHandler.clear(chatId);
            }

            String arguments = extractArguments(text, commandName);

            log.info("telegram_command_received chatId={} cmd={}", chatId, commandName);

            String response = dispatcher.dispatch(chatId, commandName, arguments);
            telegramMessageSender.send(chatId, response);
            return;
        }

        if (!trackDialogHandler.hasActiveDialog(chatId)) {
            return;
        }

        String response = trackDialogHandler.handle(chatId, text);
        telegramMessageSender.send(chatId, response);
    }

    private static String extractText(Update update) {
        if (update == null || update.message() == null || update.message().text() == null) {
            return null;
        }

        String text = update.message().text().trim();
        return text.isBlank() ? null : text;
    }

    private static boolean isCommand(String text) {
        return text.startsWith("/");
    }

    private static String extractCommandName(String text) {
        return text.split("\\s+")[0].split("@")[0];
    }

    private static String extractArguments(String text, String commandName) {
        return text.substring(commandName.length()).trim();
    }
}
