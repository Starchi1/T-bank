package backend.academy.linktracker.bot.api;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UpdatesController {

    private final TelegramBot bot;

    @PostMapping("/updates")
    public ResponseEntity<Void> postUpdate(@Valid @RequestBody LinkUpdate update) {
        String text = "Обнаружены обновления по ссылке:\n" + update.url()
                + (update.description() == null || update.description().isBlank()
                        ? ""
                        : ("\n\n" + update.description()));

        for (Long chatId : update.tgChatIds()) {
            try {
                bot.execute(new SendMessage(chatId, text));
            } catch (Exception e) {
                log.warn("bot_update_send_failed chatId={} url={}", chatId, update.url(), e);
            }
        }
        return ResponseEntity.ok().build();
    }
}
