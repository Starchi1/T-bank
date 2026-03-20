package backend.academy.linktracker.scrapper.store;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class LinkEntry {

    private final long id;
    private final URI url;
    private volatile Instant lastUpdated;

    private final Set<Long> chatIds = ConcurrentHashMap.newKeySet();
    private final Map<Long, LinkMeta> metaByChat = new ConcurrentHashMap<>();

    public LinkEntry(long id, URI url) {
        this.id = id;
        this.url = url;
        this.lastUpdated = Instant.EPOCH;
    }

    public long getId() {
        return id;
    }

    public URI getUrl() {
        return url;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void updateLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean hasChat(long chatId) {
        return chatIds.contains(chatId);
    }

    public void addChat(long chatId, LinkMeta meta) {
        chatIds.add(chatId);
        metaByChat.put(chatId, meta);
    }

    public LinkMeta removeChat(long chatId) {
        chatIds.remove(chatId);
        return metaByChat.remove(chatId);
    }

    public boolean hasNoChats() {
        return chatIds.isEmpty();
    }

    public Optional<LinkMeta> getMetaForChat(long chatId) {
        return Optional.ofNullable(metaByChat.get(chatId));
    }

    public Set<Long> getChatIdsSnapshot() {
        return Set.copyOf(chatIds);
    }
}
