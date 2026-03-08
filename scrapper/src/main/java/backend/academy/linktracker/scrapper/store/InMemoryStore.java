package backend.academy.linktracker.scrapper.store;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
public class InMemoryStore {

    // зарегистрированные чаты
    public final Set<Long> chats = ConcurrentHashMap.newKeySet();

    // chatId -> set(url)
    public final ConcurrentHashMap<Long, Set<String>> chatToUrls = new ConcurrentHashMap<>();

    // url -> entry (общая на все чаты)
    public final ConcurrentHashMap<String, LinkEntry> urlToEntry = new ConcurrentHashMap<>();

    public final AtomicLong linkSeq = new AtomicLong(0);
}
