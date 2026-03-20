package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import backend.academy.linktracker.bot.scrapper.dto.LinkResponse;
import backend.academy.linktracker.bot.service.TelegramChatRegistrationService;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
@RequiredArgsConstructor
public class ListTelegramCommand implements TelegramCommand {

    private final TelegramChatRegistrationService chatRegistrationService;
    private final ScrapperClient scrapperClient;
    private final TelegramMessagesProperties messages;

    @Override
    public String name() {
        return "/list";
    }

    @Override
    public String description() {
        return "Список отслеживаемых ссылок";
    }

    @Override
    public String handle(long chatId, String arguments) {
        chatRegistrationService.registerIfNeeded(chatId);

        String tagFilter = arguments.isBlank() ? null : arguments;

        try {
            var response = scrapperClient.listLinks(chatId);
            List<LinkResponse> links = response.links() == null ? List.of() : response.links();

            if (tagFilter != null) {
                String normalizedTag = tagFilter.toLowerCase(Locale.ROOT);
                links = links.stream()
                        .filter(link -> link.tags() != null
                                && link.tags().stream()
                                        .filter(tag -> tag != null)
                                        .map(tag -> tag.toLowerCase(Locale.ROOT))
                                        .anyMatch(normalizedTag::equals))
                        .toList();
            }

            if (links.isEmpty()) {
                return messages.getListEmpty();
            }

            return buildListMessage(links);
        } catch (HttpClientErrorException.NotFound e) {
            return messages.getListEmpty();
        } catch (Exception e) {
            return messages.getListError();
        }
    }

    private String buildListMessage(List<LinkResponse> links) {
        StringBuilder builder = new StringBuilder("Ваши ссылки:\n");

        int index = 1;
        for (LinkResponse link : links) {
            builder.append(index++).append(") ").append(link.url());

            if (link.tags() != null && !link.tags().isEmpty()) {
                builder.append(" [").append(String.join(", ", link.tags())).append("]");
            }

            builder.append("\n");
        }

        return builder.toString().trim();
    }
}
