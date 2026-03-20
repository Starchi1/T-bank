package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.store.LinkEntry;
import backend.academy.linktracker.scrapper.store.LinkMeta;
import java.net.URI;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {

    List<LinkEntry> findAll();

    List<LinkEntry> findAllByChatId(long chatId);

    Optional<LinkEntry> findByUri(URI uri);

    Optional<LinkEntry> findByChatIdAndUri(long chatId, URI uri);

    LinkEntry saveIfAbsent(URI uri);

    void bindChatToLink(long chatId, LinkEntry entry, LinkMeta meta);

    LinkMeta unbindChatFromLink(long chatId, LinkEntry entry);
}
