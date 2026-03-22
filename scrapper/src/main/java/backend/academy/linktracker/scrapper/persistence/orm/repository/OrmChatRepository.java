package backend.academy.linktracker.scrapper.persistence.orm.repository;

import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import backend.academy.linktracker.scrapper.persistence.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaChatRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "ORM"
)
public class OrmChatRepository implements ChatRepository {

    private final JpaChatRepository repository;

    @Override
    public boolean exists(long chatId) {
        return repository.existsById(chatId);
    }

    @Override
    public void create(long chatId) {
        ChatEntity entity = new ChatEntity();
        entity.setId(chatId);
        entity.setCreatedAt(Instant.now());
        repository.save(entity);
    }

    @Override
    public void delete(long chatId) {
        repository.deleteById(chatId);
    }
}
