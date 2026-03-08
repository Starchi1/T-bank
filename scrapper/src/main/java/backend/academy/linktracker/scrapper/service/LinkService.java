package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.api.dto.LinkResponse;
import backend.academy.linktracker.scrapper.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.api.error.BadRequestException;
import backend.academy.linktracker.scrapper.api.error.ConflictException;
import backend.academy.linktracker.scrapper.api.error.NotFoundException;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.external.LinkParser;
import backend.academy.linktracker.scrapper.store.InMemoryStore;
import backend.academy.linktracker.scrapper.store.LinkEntry;
import backend.academy.linktracker.scrapper.store.LinkMeta;
import java.net.URI;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final InMemoryStore store;
    private final ChatService chatService;
    private final LinkMetadataService metadataService;
    private final LinkParser parser;

    public ListLinksResponse list(long chatId) {
        chatService.ensureExists(chatId);

        Set<String> urls = store.chatToUrls.getOrDefault(chatId, Collections.emptySet());
        List<LinkResponse> links = urls.stream()
                .map(u -> toResponse(chatId, store.urlToEntry.get(u)))
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    public LinkResponse add(long chatId, AddLinkRequest req) {
        chatService.ensureExists(chatId);

        URI uri = parseHttpUri(req.link());
        store.chatToUrls.putIfAbsent(chatId, ConcurrentHashMap.newKeySet());

        String key = uri.toString();
        LinkEntry entry =
                store.urlToEntry.computeIfAbsent(key, k -> new LinkEntry(store.linkSeq.incrementAndGet(), uri));

        if (entry.chatIds.contains(chatId)) {
            throw new ConflictException("Ссылка уже отслеживается");
        }

        entry.kind = parser.kind(uri);

        List<String> tags = req.tags() == null ? List.of() : req.tags();
        List<String> filters = req.filters() == null ? List.of() : req.filters();

        entry.chatIds.add(chatId);
        entry.metaByChat.put(chatId, new LinkMeta(tags, filters));

        store.chatToUrls.get(chatId).add(key);

        metadataService
                .fetchLastUpdated(uri)
                .ifPresentOrElse(ts -> entry.lastUpdated = ts, () -> entry.lastUpdated = Instant.now());

        return toResponse(chatId, entry);
    }

    public LinkResponse remove(long chatId, RemoveLinkRequest req) {
        chatService.ensureExists(chatId);

        URI uri = parseHttpUri(req.link());
        String key = uri.toString();

        Set<String> urls = store.chatToUrls.get(chatId);
        if (urls == null || !urls.contains(key)) {
            throw new NotFoundException("Чат не существует или ссылка не найдена");
        }

        LinkEntry entry = store.urlToEntry.get(key);
        if (entry == null || !entry.chatIds.contains(chatId)) {
            throw new NotFoundException("Чат не существует или ссылка не найдена");
        }

        LinkMeta meta = entry.metaByChat.get(chatId);

        urls.remove(key);
        entry.chatIds.remove(chatId);
        entry.metaByChat.remove(chatId);

        if (entry.chatIds.isEmpty()) {
            store.urlToEntry.remove(key);
        }

        return new LinkResponse(
                entry.id,
                entry.url.toString(),
                meta == null ? List.of() : meta.tags(),
                meta == null ? List.of() : meta.filters());
    }

    private static URI parseHttpUri(String s) {
        try {
            URI uri = URI.create(s.trim());
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new BadRequestException("Некорректная ссылка");
            }
            if (uri.getHost() == null) {
                throw new BadRequestException("Некорректная ссылка");
            }
            return uri;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Некорректная ссылка");
        }
    }

    private static LinkResponse toResponse(long chatId, LinkEntry entry) {
        if (entry == null) {
            throw new NotFoundException("Ссылка не найдена");
        }
        LinkMeta meta = entry.metaByChat.get(chatId);
        return new LinkResponse(
                entry.id,
                entry.url.toString(),
                meta == null ? List.of() : meta.tags(),
                meta == null ? List.of() : meta.filters());
    }
}
