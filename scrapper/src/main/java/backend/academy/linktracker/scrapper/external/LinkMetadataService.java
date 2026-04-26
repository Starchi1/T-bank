package backend.academy.linktracker.scrapper.external;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkMetadataService {

    private final List<LinkUpdateSource> sources;

    public Optional<Instant> fetchLatestEventTime(URI uri) {
        return sources.stream()
                .filter(source -> source.supports(uri))
                .findFirst()
                .flatMap(source -> source.fetchLatestEventTime(uri));
    }

    public List<ExternalUpdate> fetchUpdatesSince(URI uri, Instant since) {
        return sources.stream()
                .filter(source -> source.supports(uri))
                .findFirst()
                .map(source -> source.fetchUpdatesSince(uri, since))
                .orElse(List.of());
    }
}
