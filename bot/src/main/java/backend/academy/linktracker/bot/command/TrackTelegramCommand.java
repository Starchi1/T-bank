package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dialog.TrackDialogHandler;
import backend.academy.linktracker.bot.service.TelegramChatRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackTelegramCommand implements TelegramCommand {

    private final TelegramChatRegistrationService chatRegistrationService;
    private final TrackDialogHandler trackDialogHandler;

    @Override
    public String name() {
        return "/track";
    }

    @Override
    public String description() {
        return "Начать отслеживание ссылки";
    }

    @Override
    public String handle(long chatId, String arguments) {
        chatRegistrationService.registerIfNeeded(chatId);
        return trackDialogHandler.start(chatId);
    }
}
