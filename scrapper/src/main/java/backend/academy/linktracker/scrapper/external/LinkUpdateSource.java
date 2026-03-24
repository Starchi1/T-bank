package backend.academy.linktracker.scrapper.external;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

public interface LinkUpdateSource {

    boolean supports(URI uri);

    Optional<Instant> fetchLastUpdated(URI uri);
}
