package backend.academy.linktracker.scrapper.persistence.sql.repository;

import backend.academy.linktracker.scrapper.domain.repository.FilterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "SQL"
)
public class SqlFilterRepository implements FilterRepository {

    private final JdbcClient jdbcClient;

    @Override
    @Transactional
    public void replaceFilters(long subscriptionId, List<String> filters) {
        jdbcClient.sql("""
                delete from subscription_filters
                where subscription_id = :subscriptionId
                """)
            .param("subscriptionId", subscriptionId)
            .update();

        for (String filter : filters) {
            addFilter(subscriptionId, filter);
        }
    }

    @Override
    @Transactional
    public void addFilter(long subscriptionId, String filter) {
        jdbcClient.sql("""
                insert into filters(name)
                values (:name)
                on conflict (name) do nothing
                """)
            .param("name", filter)
            .update();

        Long filterId = jdbcClient.sql("""
                select id
                from filters
                where name = :name
                """)
            .param("name", filter)
            .query(Long.class)
            .single();

        jdbcClient.sql("""
                insert into subscription_filters(subscription_id, filter_id)
                values (:subscriptionId, :filterId)
                on conflict do nothing
                """)
            .param("subscriptionId", subscriptionId)
            .param("filterId", filterId)
            .update();
    }

    @Override
    @Transactional
    public void removeFilter(long subscriptionId, String filter) {
        jdbcClient.sql("""
                delete from subscription_filters
                where subscription_id = :subscriptionId
                  and filter_id = (select id from filters where name = :name)
                """)
            .param("subscriptionId", subscriptionId)
            .param("name", filter)
            .update();
    }

    @Override
    public List<String> findFilters(long subscriptionId) {
        return jdbcClient.sql("""
                select f.name
                from subscription_filters sf
                join filters f on f.id = sf.filter_id
                where sf.subscription_id = :subscriptionId
                order by f.name
                """)
            .param("subscriptionId", subscriptionId)
            .query(String.class)
            .list();
    }
}
