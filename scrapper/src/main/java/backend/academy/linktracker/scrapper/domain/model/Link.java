package backend.academy.linktracker.scrapper.domain.model;

import java.net.URI;
import java.time.Instant;

public record Link(
    long id,
    URI url,
    Instant lastUpdatedAt,
    Instant lastCheckedAt
) {
}
