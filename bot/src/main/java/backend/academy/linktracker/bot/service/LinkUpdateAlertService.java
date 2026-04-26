package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateAlertService implements BotUpdateReceiver {

    private final TelegramMessageSender telegramMessageSender;

    @Override
    public void receive(LinkUpdate update) {
        String text = buildMessage(update);

        for (Long chatId : update.tgChatIds()) {
            try {
                telegramMessageSender.send(chatId, text);
            } catch (Exception e) {
                log.warn("bot_update_send_failed chatId={} url={}", chatId, update.url(), e);
            }
        }
    }

    public void send(LinkUpdate update) {
        receive(update);
    }

    private String buildMessage(LinkUpdate update) {
        String description = update.description();

        if (description == null || description.isBlank()) {
            return "Обнаружены обновления по ссылке:\n" + update.url();
        }

        return "Обнаружены обновления по ссылке:\n" + update.url() + "\n\n" + description;
    }
}
