package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramChatRegistrationService {

    private final ScrapperClient scrapperClient;

    public void registerIfNeeded(long chatId) {
        try {
            scrapperClient.registerChat(chatId);
        } catch (HttpClientErrorException.Conflict ignored) {
            // chat already exists
        } catch (Exception e) {
            log.warn("chat_register_failed chatId={} (ignored)", chatId, e);
        }
    }
}
