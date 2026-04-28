package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import backend.academy.linktracker.bot.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.service.TelegramChatRegistrationService;
import backend.academy.linktracker.bot.util.HttpUrlValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
@RequiredArgsConstructor
public class UntrackTelegramCommand implements TelegramCommand {

    private final TelegramChatRegistrationService chatRegistrationService;
    private final ScrapperClient scrapperClient;
    private final TelegramMessagesProperties messages;
    private final HttpUrlValidator httpUrlValidator;

    @Override
    public String name() {
        return "/untrack";
    }

    @Override
    public String description() {
        return "Прекратить отслеживание ссылки";
    }

    @Override
    public String handle(long chatId, String arguments) {
        chatRegistrationService.registerIfNeeded(chatId);

        if (arguments.isBlank()) {
            return messages.getUntrackUsage();
        }

        if (!httpUrlValidator.isValid(arguments)) {
            return messages.getInvalidLink();
        }

        try {
            scrapperClient.removeLink(chatId, new RemoveLinkRequest(arguments));
            return messages.getUntrackDone();
        } catch (HttpClientErrorException.NotFound e) {
            return messages.getUntrackNotFound();
        } catch (Exception e) {
            return messages.getUntrackError();
        }
    }
}
