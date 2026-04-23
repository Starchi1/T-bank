package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnknownCommandMessageProvider {

    private final TelegramMessagesProperties messages;

    public String getMessage() {
        return messages.getUnknown();
    }
}
