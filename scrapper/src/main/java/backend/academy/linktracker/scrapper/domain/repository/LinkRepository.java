package backend.academy.linktracker.scrapper.domain.repository;

import backend.academy.linktracker.scrapper.domain.model.Link;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    Optional<Link> findByUrl(URI url);

    Optional<Link> findById(long id);

    Link create(URI url, Instant lastUpdatedAt);

    void updateLastUpdated(long linkId, Instant lastUpdatedAt);

    void updateLastChecked(long linkId, Instant lastCheckedAt);

    void delete(long linkId);

    List<Link> findPage(int limit, int offset);
}
