package backend.academy.linktracker.scrapper.repository.memory;

import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.store.LinkEntry;
import backend.academy.linktracker.scrapper.store.LinkMeta;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements LinkRepository {

    private final ConcurrentHashMap<String, LinkEntry> urlToEntry = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Set<String>> chatToUrls = new ConcurrentHashMap<>();
    private final AtomicLong linkSeq = new AtomicLong(0);

    @Override
    public List<LinkEntry> findAll() {
        return new ArrayList<>(urlToEntry.values());
    }

    @Override
    public List<LinkEntry> findAllByChatId(long chatId) {
        Set<String> urls = chatToUrls.getOrDefault(chatId, Collections.emptySet());

        return urls.stream().map(urlToEntry::get).filter(entry -> entry != null).toList();
    }

    @Override
    public java.util.Optional<LinkEntry> findByUri(URI uri) {
        return java.util.Optional.ofNullable(urlToEntry.get(key(uri)));
    }

    @Override
    public java.util.Optional<LinkEntry> findByChatIdAndUri(long chatId, URI uri) {
        Set<String> urls = chatToUrls.get(chatId);
        if (urls == null || !urls.contains(key(uri))) {
            return java.util.Optional.empty();
        }

        LinkEntry entry = urlToEntry.get(key(uri));
        if (entry == null || !entry.hasChat(chatId)) {
            return java.util.Optional.empty();
        }

        return java.util.Optional.of(entry);
    }

    @Override
    public LinkEntry saveIfAbsent(URI uri) {
        return urlToEntry.computeIfAbsent(key(uri), ignored -> new LinkEntry(linkSeq.incrementAndGet(), uri));
    }

    @Override
    public void bindChatToLink(long chatId, LinkEntry entry, LinkMeta meta) {
        chatToUrls.putIfAbsent(chatId, ConcurrentHashMap.newKeySet());
        chatToUrls.get(chatId).add(key(entry.getUrl()));
        entry.addChat(chatId, meta);
    }

    @Override
    public LinkMeta unbindChatFromLink(long chatId, LinkEntry entry) {
        Set<String> urls = chatToUrls.get(chatId);
        if (urls != null) {
            urls.remove(key(entry.getUrl()));
        }

        LinkMeta meta = entry.removeChat(chatId);

        if (entry.hasNoChats()) {
            urlToEntry.remove(key(entry.getUrl()));
        }

        return meta;
    }

    private String key(URI uri) {
        return uri.toString();
    }
}
