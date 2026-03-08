package backend.academy.linktracker.scrapper.store;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class LinkEntry {
    public final long id;
    public final URI url;
    public volatile Instant lastUpdated;

    public final Set<Long> chatIds = ConcurrentHashMap.newKeySet();
    public final Map<Long, LinkMeta> metaByChat = new ConcurrentHashMap<>();

    public LinkEntry(long id, URI url) {
        this.id = id;
        this.url = url;
        this.lastUpdated = Instant.EPOCH;
    }
}
