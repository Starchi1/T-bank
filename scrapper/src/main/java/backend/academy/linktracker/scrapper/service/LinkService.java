package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.api.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.api.dto.LinkResponse;
import backend.academy.linktracker.scrapper.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.api.error.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.api.error.LinkNotFoundException;
import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.domain.model.Subscription;
import backend.academy.linktracker.scrapper.domain.model.SubscriptionView;
import backend.academy.linktracker.scrapper.domain.repository.FilterRepository;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repository.TagRepository;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.parser.HttpLinkParser;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TagRepository tagRepository;
    private final FilterRepository filterRepository;
    private final ChatService chatService;
    private final LinkMetadataService metadataService;
    private final HttpLinkParser httpLinkParser;

    @Transactional(readOnly = true)
    public ListLinksResponse list(long chatId) {
        chatService.ensureExists(chatId);

        List<LinkResponse> links = subscriptionRepository.findByChatId(chatId)
            .stream()
            .map(this::toResponse)
            .toList();

        return new ListLinksResponse(links, links.size());
    }

    @Transactional
    public LinkResponse add(long chatId, AddLinkRequest request) {
        chatService.ensureExists(chatId);

        URI uri = httpLinkParser.parse(request.link());

        Link link = linkRepository.findByUrl(uri)
            .orElseGet(() -> {
                Instant lastUpdated = metadataService
                    .fetchLastUpdated(uri)
                    .orElse(Instant.now());
                return linkRepository.create(uri, lastUpdated);
            });

        if (subscriptionRepository.exists(chatId, link.id())) {
            throw new LinkAlreadyTrackedException("Ссылка уже отслеживается");
        }

        Subscription subscription = subscriptionRepository.create(chatId, link.id());

        List<String> tags = normalize(request.tags());
        List<String> filters = normalize(request.filters());

        tagRepository.replaceTags(subscription.id(), tags);
        filterRepository.replaceFilters(subscription.id(), filters);

        return new LinkResponse(
            link.id(),
            link.url().toString(),
            tags,
            filters
        );
    }

    @Transactional
    public LinkResponse remove(long chatId, RemoveLinkRequest request) {
        chatService.ensureExists(chatId);

        URI uri = httpLinkParser.parse(request.link());

        Link link = linkRepository.findByUrl(uri)
            .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));

        Subscription subscription = subscriptionRepository
            .findByChatIdAndLinkId(chatId, link.id())
            .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));

        List<String> tags = tagRepository.findTags(subscription.id());
        List<String> filters = filterRepository.findFilters(subscription.id());

        subscriptionRepository.delete(chatId, link.id());

        if (subscriptionRepository.findChatIdsByLinkId(link.id()).isEmpty()) {
            linkRepository.delete(link.id());
        }

        return new LinkResponse(
            link.id(),
            link.url().toString(),
            tags,
            filters
        );
    }

    private LinkResponse toResponse(SubscriptionView view) {
        List<String> tags = tagRepository.findTags(view.subscriptionId());
        List<String> filters = filterRepository.findFilters(view.subscriptionId());

        return new LinkResponse(
            view.linkId(),
            view.url(),
            tags,
            filters
        );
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
