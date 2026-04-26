package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;

public interface BotUpdateReceiver {
    void receive(LinkUpdate update);
}
