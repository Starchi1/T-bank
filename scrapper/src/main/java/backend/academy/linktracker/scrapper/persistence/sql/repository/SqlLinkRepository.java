package backend.academy.linktracker.scrapper.persistence.sql.repository;

import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import java.net.URI;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.persistence", name = "access-type", havingValue = "SQL")
public class SqlLinkRepository implements LinkRepository {

    private final JdbcClient jdbcClient;

    @Override
    public Optional<Link> findByUrl(URI url) {
        return jdbcClient
                .sql("""
                select id, url, last_updated_at, last_checked_at
                from links
                where url = :url
                """)
                .param("url", url.toString())
                .query((resultSet, rowNum) -> new Link(
                        resultSet.getLong("id"),
                        URI.create(resultSet.getString("url")),
                        resultSet.getTimestamp("last_updated_at").toInstant(),
                        resultSet.getTimestamp("last_checked_at").toInstant()))
                .optional();
    }

    @Override
    public Optional<Link> findById(long id) {
        return jdbcClient
                .sql("""
                select id, url, last_updated_at, last_checked_at
                from links
                where id = :id
                """)
                .param("id", id)
                .query((resultSet, rowNum) -> new Link(
                        resultSet.getLong("id"),
                        URI.create(resultSet.getString("url")),
                        resultSet.getTimestamp("last_updated_at").toInstant(),
                        resultSet.getTimestamp("last_checked_at").toInstant()))
                .optional();
    }

    @Override
    public Link create(URI url, Instant lastUpdatedAt) {
        Long id = jdbcClient
                .sql("""
                insert into links(url, last_updated_at, last_checked_at)
                values (:url, :lastUpdatedAt, :lastCheckedAt)
                returning id
                """)
                .param("url", url.toString())
                .param("lastUpdatedAt", Timestamp.from(lastUpdatedAt))
                .param("lastCheckedAt", Timestamp.from(Instant.EPOCH))
                .query(Long.class)
                .single();

        return new Link(id, url, lastUpdatedAt, Instant.EPOCH);
    }

    @Override
    public void updateLastUpdated(long linkId, Instant lastUpdatedAt) {
        jdbcClient
                .sql("""
                update links
                set last_updated_at = :lastUpdatedAt
                where id = :id
                """)
                .param("id", linkId)
                .param("lastUpdatedAt", Timestamp.from(lastUpdatedAt))
                .update();
    }

    @Override
    public void updateLastChecked(long linkId, Instant lastCheckedAt) {
        jdbcClient
                .sql("""
                update links
                set last_checked_at = :lastCheckedAt
                where id = :id
                """)
                .param("id", linkId)
                .param("lastCheckedAt", Timestamp.from(lastCheckedAt))
                .update();
    }

    @Override
    public void delete(long linkId) {
        jdbcClient.sql("""
                delete from links
                where id = :id
                """).param("id", linkId).update();
    }

    @Override
    public List<Link> findPage(int limit, int offset) {
        return jdbcClient
                .sql("""
                select id, url, last_updated_at, last_checked_at
                from links
                order by id
                limit :limit offset :offset
                """)
                .param("limit", limit)
                .param("offset", offset)
                .query((resultSet, rowNum) -> new Link(
                        resultSet.getLong("id"),
                        URI.create(resultSet.getString("url")),
                        resultSet.getTimestamp("last_updated_at").toInstant(),
                        resultSet.getTimestamp("last_checked_at").toInstant()))
                .list();
    }
}
