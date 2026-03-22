package backend.academy.linktracker.scrapper.domain.model;

import java.time.Instant;

public record Chat(
    long id,
    Instant createdAt
) {
}
