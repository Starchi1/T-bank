package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notifications", name = "transport", havingValue = "http")
public class HttpUpdateSender implements UpdateSender {
    private final BotClient botClient;

    @Override
    public void send(LinkUpdate update) {
        botClient.postUpdate(update);
    }

    @Override
    public void sendFailureReport(long chatId, String description) {
        botClient.postUpdate(new LinkUpdate(0L, "failure-report", description, List.of(chatId)));
    }
}
