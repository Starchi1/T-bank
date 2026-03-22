package backend.academy.linktracker.scrapper.persistence.orm.repository;

import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.persistence.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaLinkRepository;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "ORM"
)
public class OrmLinkRepository implements LinkRepository {

    private final JpaLinkRepository repository;

    @Override
    public Optional<Link> findByUrl(URI url) {
        return repository.findByUrl(url.toString()).map(this::toDomain);
    }

    @Override
    public Optional<Link> findById(long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Link create(URI url, Instant lastUpdatedAt) {
        LinkEntity entity = new LinkEntity();
        entity.setUrl(url.toString());
        entity.setLastUpdatedAt(lastUpdatedAt);
        entity.setLastCheckedAt(Instant.EPOCH);
        return toDomain(repository.save(entity));
    }

    @Override
    public void updateLastUpdated(long linkId, Instant lastUpdatedAt) {
        LinkEntity entity = repository.findById(linkId).orElseThrow();
        entity.setLastUpdatedAt(lastUpdatedAt);
        repository.save(entity);
    }

    @Override
    public void updateLastChecked(long linkId, Instant lastCheckedAt) {
        LinkEntity entity = repository.findById(linkId).orElseThrow();
        entity.setLastCheckedAt(lastCheckedAt);
        repository.save(entity);
    }

    @Override
    public void delete(long linkId) {
        repository.deleteById(linkId);
    }

    @Override
    public List<Link> findPage(int limit, int offset) {
        int page = offset / limit;

        return repository.findAll(
                PageRequest.of(page, limit, Sort.by(Sort.Direction.ASC, "id"))
            )
            .stream()
            .map(this::toDomain)
            .toList();
    }

    private Link toDomain(LinkEntity entity) {
        return new Link(
            entity.getId(),
            URI.create(entity.getUrl()),
            entity.getLastUpdatedAt(),
            entity.getLastCheckedAt()
        );
    }
}
