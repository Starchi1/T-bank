package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;

public interface UpdateSender {
    void send(LinkUpdate update);

    void sendFailureReport(long chatId, String description);
}
