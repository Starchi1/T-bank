package backend.academy.linktracker.scrapper.external;

import java.time.Instant;

public record ExternalUpdate(
        Instant createdAt, String title, String author, String preview, String url, UpdateType type) {}
