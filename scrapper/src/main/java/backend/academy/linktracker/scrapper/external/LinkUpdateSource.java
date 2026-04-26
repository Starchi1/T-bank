package backend.academy.linktracker.scrapper.external;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkUpdateSource {

    boolean supports(URI uri);

    Optional<Instant> fetchLatestEventTime(URI uri);

    List<ExternalUpdate> fetchUpdatesSince(URI uri, Instant since);
}
