package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HttpUpdateSender implements UpdateSender {

    private final BotClient botClient;

    @Override
    public void send(LinkUpdate update) {
        botClient.postUpdate(update);
    }
}
