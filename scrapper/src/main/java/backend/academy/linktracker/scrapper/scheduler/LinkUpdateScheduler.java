package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.external.ExternalUpdate;
import backend.academy.linktracker.scrapper.properties.SchedulerProperties;
import backend.academy.linktracker.scrapper.service.LinkCheckResult;
import backend.academy.linktracker.scrapper.service.LinkCheckService;
import backend.academy.linktracker.scrapper.service.UpdateMessageFormatter;
import backend.academy.linktracker.scrapper.service.UpdateSender;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkCheckService linkCheckService;
    private final UpdateSender updateSender;
    private final UpdateMessageFormatter messageFormatter;
    private final SchedulerProperties schedulerProperties;
    private final ExecutorService schedulerExecutor;

    @Scheduled(fixedDelayString = "#{@schedulerProperties.interval.toMillis()}")
    public void tick() {
        int offset = 0;
        Map<Long, List<String>> failedByChat = new HashMap<>();

        while (true) {
            List<Link> links = linkRepository.findPage(schedulerProperties.getBatchSize(), offset);
            if (links.isEmpty()) {
                break;
            }

            List<LinkCheckResult> results = processBatch(links);

            for (LinkCheckResult result : results) {
                linkRepository.updateLastChecked(result.link().id(), result.checkedAt());

                if (result.error() != null) {
                    collectFailure(result.link(), failedByChat);
                    log.warn("link_check_failed url={} error={}", result.link().url(), result.error());
                    continue;
                }

                dispatchUpdates(result, failedByChat);
            }

            offset += schedulerProperties.getBatchSize();
        }

        sendFailureReports(failedByChat);
    }

    private List<LinkCheckResult> processBatch(List<Link> links) {
        if (schedulerProperties.getThreads() <= 1 || links.size() <= 1) {
            return links.stream().map(linkCheckService::check).toList();
        }

        List<Callable<LinkCheckResult>> tasks = links.stream()
                .<Callable<LinkCheckResult>>map(link -> () -> linkCheckService.check(link))
                .toList();

        try {
            List<Future<LinkCheckResult>> futures = schedulerExecutor.invokeAll(tasks);
            List<LinkCheckResult> results = new ArrayList<>(futures.size());

            for (Future<LinkCheckResult> future : futures) {
                try {
                    results.add(future.get());
                } catch (Exception exception) {
                    log.warn("scheduler_link_future_failed", exception);
                }
            }

            return results;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("scheduler_batch_interrupted", exception);
            return links.stream().map(linkCheckService::check).toList();
        } catch (Exception exception) {
            log.warn("scheduler_batch_parallel_failed", exception);
            return links.stream().map(linkCheckService::check).toList();
        }
    }

    private void dispatchUpdates(LinkCheckResult result, Map<Long, List<String>> failedByChat) {
        if (result.updates().isEmpty()) {
            return;
        }

        List<Long> chatIds =
                subscriptionRepository.findChatIdsByLinkId(result.link().id());
        if (chatIds.isEmpty()) {
            return;
        }

        try {
            for (ExternalUpdate update : result.updates()) {
                updateSender.send(new LinkUpdate(
                        result.link().id(), result.link().url().toString(), messageFormatter.format(update), chatIds));
            }

            Instant latest = result.updates().stream()
                    .map(ExternalUpdate::createdAt)
                    .max(Comparator.naturalOrder())
                    .orElse(result.link().lastUpdatedAt());

            linkRepository.updateLastUpdated(result.link().id(), latest);

            log.info(
                    "link_updated_notified url={} updates={} chats={}",
                    result.link().url(),
                    result.updates().size(),
                    chatIds.size());
        } catch (Exception exception) {
            log.warn("notification_send_failed url={}", result.link().url(), exception);
            collectFailure(result.link(), failedByChat);
        }
    }

    private void collectFailure(Link link, Map<Long, List<String>> failedByChat) {
        List<Long> chatIds = subscriptionRepository.findChatIdsByLinkId(link.id());

        for (Long chatId : chatIds) {
            failedByChat
                    .computeIfAbsent(chatId, ignored -> new ArrayList<>())
                    .add(link.url().toString());
        }
    }

    private void sendFailureReports(Map<Long, List<String>> failedByChat) {
        for (Map.Entry<Long, List<String>> entry : failedByChat.entrySet()) {
            String body = "Не удалось проверить ссылки:\n"
                    + entry.getValue().stream()
                            .distinct()
                            .sorted()
                            .map(value -> "- " + value)
                            .collect(Collectors.joining("\n"));

            try {
                updateSender.sendFailureReport(entry.getKey(), body);
            } catch (Exception exception) {
                log.warn("failure_report_send_failed chatId={}", entry.getKey(), exception);
            }
        }
    }
}
