package backend.academy.linktracker.scrapper.bot.client;

import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface BotClient {

    @PostExchange("/updates")
    void postUpdate(@RequestBody LinkUpdate update);
}
