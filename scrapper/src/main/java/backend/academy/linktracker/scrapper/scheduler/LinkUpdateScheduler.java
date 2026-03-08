package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.store.InMemoryStore;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {

    private final InMemoryStore store;
    private final LinkMetadataService metadataService;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval:PT30S}")
    public void tick() {
        for (var entry : store.urlToEntry.values()) {
            try {
                var updatedOpt = metadataService.fetchLastUpdated(entry.url);
                if (updatedOpt.isEmpty()) {
                    continue;
                }

                Instant updated = updatedOpt.orElseThrow();
                if (!updated.isAfter(entry.lastUpdated)) {
                    continue;
                }

                entry.lastUpdated = updated;

                List<Long> chatIds = new ArrayList<>(entry.chatIds);
                if (chatIds.isEmpty()) {
                    continue;
                }

                botClient.postUpdate(new LinkUpdate(
                        entry.id, entry.url.toString(), "Изменения обнаружены (заглушка уведомления).", chatIds));

                log.info("link_updated_notified url={} chats={}", entry.url, chatIds.size());
            } catch (Exception e) {
                log.warn("scheduler_check_failed url={}", entry.url, e);
            }
        }
    }
}
