package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.external.ExternalUpdate;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkCheckService {
    private final LinkMetadataService metadataService;

    public LinkCheckResult check(Link link) {
        Instant checkedAt = Instant.now();
        try {
            List<ExternalUpdate> updates = metadataService.fetchUpdatesSince(link.url(), link.lastUpdatedAt());
            return new LinkCheckResult(link, updates, null, checkedAt);
        } catch (Exception exception) {
            String message =
                    exception.getMessage() == null || exception.getMessage().isBlank()
                            ? exception.getClass().getSimpleName()
                            : exception.getMessage();
            return new LinkCheckResult(link, List.of(), message, checkedAt);
        }
    }
}
