package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.store.LinkEntry;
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

    private final LinkRepository linkRepository;
    private final LinkMetadataService metadataService;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval:PT30S}")
    public void tick() {
        for (LinkEntry entry : linkRepository.findAll()) {
            processEntry(entry);
        }
    }

    private void processEntry(LinkEntry entry) {
        try {
            var updatedOpt = metadataService.fetchLastUpdated(entry.getUrl());
            if (updatedOpt.isEmpty()) {
                return;
            }

            Instant updated = updatedOpt.orElseThrow();
            if (!updated.isAfter(entry.getLastUpdated())) {
                return;
            }

            entry.updateLastUpdated(updated);

            List<Long> chatIds = new ArrayList<>(entry.getChatIdsSnapshot());
            if (chatIds.isEmpty()) {
                return;
            }

            botClient.postUpdate(new LinkUpdate(
                    entry.getId(), entry.getUrl().toString(), "Изменения обнаружены (заглушка уведомления).", chatIds));

            log.info("link_updated_notified url={} chats={}", entry.getUrl(), chatIds.size());
        } catch (Exception e) {
            log.warn("scheduler_check_failed url={}", entry.getUrl(), e);
        }
    }
}
