package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {

    private static final int PAGE_SIZE = 100;

    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkMetadataService metadataService;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval:PT30S}")
    public void tick() {
        int offset = 0;

        while (true) {
            List<Link> links = linkRepository.findPage(PAGE_SIZE, offset);
            if (links.isEmpty()) {
                return;
            }

            for (Link link : links) {
                process(link);
            }

            offset += PAGE_SIZE;
        }
    }

    private void process(Link link) {
        try {
            linkRepository.updateLastChecked(link.id(), Instant.now());

            var updatedOpt = metadataService.fetchLastUpdated(link.url());
            if (updatedOpt.isEmpty()) {
                return;
            }

            Instant updated = updatedOpt.orElseThrow();
            if (!updated.isAfter(link.lastUpdatedAt())) {
                return;
            }

            linkRepository.updateLastUpdated(link.id(), updated);

            List<Long> chatIds = subscriptionRepository.findChatIdsByLinkId(link.id());
            if (chatIds.isEmpty()) {
                return;
            }

            botClient.postUpdate(
                new LinkUpdate(
                    link.id(),
                    link.url().toString(),
                    "Изменения обнаружены.",
                    chatIds
                )
            );

            log.info("link_updated_notified url={} chats={}", link.url(), chatIds.size());
        } catch (Exception exception) {
            log.warn("scheduler_check_failed url={}", link.url(), exception);
        }
    }
}
