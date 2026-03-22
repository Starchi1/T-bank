package backend.academy.linktracker.scrapper.persistence.sql.repository;

import backend.academy.linktracker.scrapper.domain.repository.TagRepository;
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
public class SqlTagRepository implements TagRepository {

    private final JdbcClient jdbcClient;

    @Override
    @Transactional
    public void replaceTags(long subscriptionId, List<String> tags) {
        jdbcClient.sql("""
                delete from subscription_tags
                where subscription_id = :subscriptionId
                """)
            .param("subscriptionId", subscriptionId)
            .update();

        for (String tag : tags) {
            addTag(subscriptionId, tag);
        }
    }

    @Override
    @Transactional
    public void addTag(long subscriptionId, String tag) {
        jdbcClient.sql("""
                insert into tags(name)
                values (:name)
                on conflict (name) do nothing
                """)
            .param("name", tag)
            .update();

        Long tagId = jdbcClient.sql("""
                select id
                from tags
                where name = :name
                """)
            .param("name", tag)
            .query(Long.class)
            .single();

        jdbcClient.sql("""
                insert into subscription_tags(subscription_id, tag_id)
                values (:subscriptionId, :tagId)
                on conflict do nothing
                """)
            .param("subscriptionId", subscriptionId)
            .param("tagId", tagId)
            .update();
    }

    @Override
    @Transactional
    public void removeTag(long subscriptionId, String tag) {
        jdbcClient.sql("""
                delete from subscription_tags
                where subscription_id = :subscriptionId
                  and tag_id = (select id from tags where name = :name)
                """)
            .param("subscriptionId", subscriptionId)
            .param("name", tag)
            .update();
    }

    @Override
    public List<String> findTags(long subscriptionId) {
        return jdbcClient.sql("""
                select t.name
                from subscription_tags st
                join tags t on t.id = st.tag_id
                where st.subscription_id = :subscriptionId
                order by t.name
                """)
            .param("subscriptionId", subscriptionId)
            .query(String.class)
            .list();
    }
}
