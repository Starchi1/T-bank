package backend.academy.linktracker.scrapper.persistence.sql.repository;

import backend.academy.linktracker.scrapper.domain.model.Subscription;
import backend.academy.linktracker.scrapper.domain.model.SubscriptionView;
import backend.academy.linktracker.scrapper.domain.repository.SubscriptionRepository;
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
public class SqlSubscriptionRepository implements SubscriptionRepository {
    private final JdbcClient jdbcClient;

    @Override
    public boolean exists(long chatId, long linkId) {
        return jdbcClient
                .sql("""
                select exists(
                    select 1
                    from subscriptions
                    where chat_id = :chatId and link_id = :linkId
                )
                """)
                .param("chatId", chatId)
                .param("linkId", linkId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public Subscription create(long chatId, long linkId) {
        Instant createdAt = Instant.now();

        Long id = jdbcClient
                .sql("""
                insert into subscriptions(chat_id, link_id, created_at)
                values (:chatId, :linkId, :createdAt)
                returning id
                """)
                .param("chatId", chatId)
                .param("linkId", linkId)
                .param("createdAt", Timestamp.from(createdAt))
                .query(Long.class)
                .single();

        return new Subscription(id, chatId, linkId, createdAt);
    }

    @Override
    public void delete(long chatId, long linkId) {
        jdbcClient.sql("""
                delete from subscriptions
                where chat_id = :chatId and link_id = :linkId
                """).param("chatId", chatId).param("linkId", linkId).update();
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId) {
        return jdbcClient
                .sql("""
                select id, chat_id, link_id, created_at
                from subscriptions
                where chat_id = :chatId and link_id = :linkId
                """)
                .param("chatId", chatId)
                .param("linkId", linkId)
                .query((resultSet, rowNum) -> new Subscription(
                        resultSet.getLong("id"),
                        resultSet.getLong("chat_id"),
                        resultSet.getLong("link_id"),
                        resultSet.getTimestamp("created_at").toInstant()))
                .optional();
    }

    @Override
    public List<SubscriptionView> findByChatId(long chatId) {
        return jdbcClient
                .sql("""
                select s.id as subscription_id, s.link_id, l.url
                from subscriptions s
                join links l on l.id = s.link_id
                where s.chat_id = :chatId
                order by s.id
                """)
                .param("chatId", chatId)
                .query((resultSet, rowNum) -> new SubscriptionView(
                        resultSet.getLong("subscription_id"), resultSet.getLong("link_id"), resultSet.getString("url")))
                .list();
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return jdbcClient.sql("""
                select chat_id
                from subscriptions
                where link_id = :linkId
                order by chat_id
                """).param("linkId", linkId).query(Long.class).list();
    }
}
