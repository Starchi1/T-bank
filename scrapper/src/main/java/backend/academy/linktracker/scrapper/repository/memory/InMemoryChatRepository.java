package backend.academy.linktracker.scrapper.repository.memory;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatRepository implements ChatRepository {

    private final Set<Long> chats = ConcurrentHashMap.newKeySet();

    @Override
    public boolean add(long chatId) {
        return chats.add(chatId);
    }

    @Override
    public boolean exists(long chatId) {
        return chats.contains(chatId);
    }

    @Override
    public boolean remove(long chatId) {
        return chats.remove(chatId);
    }
}
