package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import backend.academy.linktracker.bot.service.TelegramChatRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartTelegramCommand implements TelegramCommand {

    private final TelegramChatRegistrationService chatRegistrationService;
    private final TelegramMessagesProperties messages;

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public String description() {
        return "Начало работы";
    }

    @Override
    public String handle(long chatId, String arguments) {
        chatRegistrationService.registerIfNeeded(chatId);
        return messages.getStart();
    }
}
