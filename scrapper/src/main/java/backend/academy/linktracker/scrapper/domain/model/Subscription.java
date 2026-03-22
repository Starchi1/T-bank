package backend.academy.linktracker.scrapper.domain.model;

import java.time.Instant;

public record Subscription(
    long id,
    long chatId,
    long linkId,
    Instant createdAt
) {
}
