package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.api.dto.LinkResponse;
import backend.academy.linktracker.scrapper.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.api.error.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.api.error.LinkNotFoundException;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.parser.HttpLinkParser;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.store.LinkEntry;
import backend.academy.linktracker.scrapper.store.LinkMeta;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final LinkRepository linkRepository;
    private final ChatService chatService;
    private final LinkMetadataService metadataService;
    private final HttpLinkParser httpLinkParser;

    public ListLinksResponse list(long chatId) {
        chatService.ensureExists(chatId);

        List<LinkResponse> links = linkRepository.findAllByChatId(chatId).stream()
                .map(entry -> toResponse(chatId, entry))
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    public LinkResponse add(long chatId, AddLinkRequest request) {
        chatService.ensureExists(chatId);

        URI uri = httpLinkParser.parse(request.link());
        LinkEntry entry = linkRepository.saveIfAbsent(uri);

        if (entry.hasChat(chatId)) {
            throw new LinkAlreadyTrackedException("Ссылка уже отслеживается");
        }

        List<String> tags = normalize(request.tags());
        List<String> filters = normalize(request.filters());

        linkRepository.bindChatToLink(chatId, entry, new LinkMeta(tags, filters));

        metadataService
                .fetchLastUpdated(uri)
                .ifPresentOrElse(entry::updateLastUpdated, () -> entry.updateLastUpdated(Instant.now()));

        return toResponse(chatId, entry);
    }

    public LinkResponse remove(long chatId, RemoveLinkRequest request) {
        chatService.ensureExists(chatId);

        URI uri = httpLinkParser.parse(request.link());

        LinkEntry entry = linkRepository
                .findByChatIdAndUri(chatId, uri)
                .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));

        LinkMeta meta = linkRepository.unbindChatFromLink(chatId, entry);

        return new LinkResponse(
                entry.getId(),
                entry.getUrl().toString(),
                meta == null ? List.of() : meta.tags(),
                meta == null ? List.of() : meta.filters());
    }

    private LinkResponse toResponse(long chatId, LinkEntry entry) {
        LinkMeta meta = entry.getMetaForChat(chatId).orElse(null);

        return new LinkResponse(
                entry.getId(),
                entry.getUrl().toString(),
                meta == null ? List.of() : meta.tags(),
                meta == null ? List.of() : meta.filters());
    }

    private List<String> normalize(List<String> values) {
        if (values == null) {
            return List.of();
        }

        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }
}
