package backend.academy.linktracker.scrapper.persistence.sql.repository;

import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "SQL"
)
public class SqlChatRepository implements ChatRepository {

    private final JdbcClient jdbcClient;

    @Override
    public boolean exists(long chatId) {
        return jdbcClient.sql("""
                select exists(select 1 from chats where id = :id)
                """)
            .param("id", chatId)
            .query(Boolean.class)
            .single();
    }

    @Override
    public void create(long chatId) {
        jdbcClient.sql("""
                insert into chats(id)
                values (:id)
                """)
            .param("id", chatId)
            .update();
    }

    @Override
    public void delete(long chatId) {
        jdbcClient.sql("""
                delete from chats
                where id = :id
                """)
            .param("id", chatId)
            .update();
    }
}
