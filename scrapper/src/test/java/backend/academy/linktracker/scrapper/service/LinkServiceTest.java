package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.scrapper.api.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.api.dto.LinkResponse;
import backend.academy.linktracker.scrapper.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.api.error.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.api.error.LinkNotFoundException;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.external.LinkUpdateSource;
import backend.academy.linktracker.scrapper.parser.HttpLinkParser;
import backend.academy.linktracker.scrapper.repository.memory.InMemoryChatRepository;
import backend.academy.linktracker.scrapper.repository.memory.InMemoryLinkRepository;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LinkServiceTest {

    @Test
    void add_shouldAddLinkAndNormalizeTagsAndFilters() {
        Instant updatedAt = Instant.parse("2026-03-19T10:15:30Z");
        TestContext context = new TestContext(Optional.of(updatedAt));

        LinkResponse response = context.linkService.add(
                context.chatId,
                new AddLinkRequest(
                        "https://github.com/test/repo",
                        List.of("java", " backend ", "java", " "),
                        List.of("f1", " f1 ", "f2")));

        assertEquals(1L, response.id());
        assertEquals("https://github.com/test/repo", response.url());
        assertEquals(List.of("java", "backend"), response.tags());
        assertEquals(List.of("f1", "f2"), response.filters());

        ListLinksResponse listResponse = context.linkService.list(context.chatId);
        assertEquals(1, listResponse.size());
        assertEquals(updatedAt, context.linkRepository.findAll().getFirst().getLastUpdated());
    }

    @Test
    void add_shouldThrowWhenLinkAlreadyTracked() {
        TestContext context = new TestContext(Optional.empty());

        context.linkService.add(
                context.chatId, new AddLinkRequest("https://github.com/test/repo", List.of("java"), List.of()));

        assertThrows(
                LinkAlreadyTrackedException.class,
                () -> context.linkService.add(
                        context.chatId,
                        new AddLinkRequest("https://github.com/test/repo", List.of("java"), List.of())));
    }

    @Test
    void list_shouldReturnLinksForChat() {
        TestContext context = new TestContext(Optional.empty());

        context.linkService.add(
                context.chatId,
                new AddLinkRequest("https://github.com/test/repo", List.of("java", "backend"), List.of("f1")));

        ListLinksResponse response = context.linkService.list(context.chatId);

        assertEquals(1, response.size());
        assertEquals(1, response.links().size());

        LinkResponse link = response.links().getFirst();
        assertEquals("https://github.com/test/repo", link.url());
        assertEquals(List.of("java", "backend"), link.tags());
        assertEquals(List.of("f1"), link.filters());
    }

    @Test
    void remove_shouldRemoveLinkAndReturnRemovedMeta() {
        TestContext context = new TestContext(Optional.empty());

        context.linkService.add(
                context.chatId, new AddLinkRequest("https://github.com/test/repo", List.of("java"), List.of("f1")));

        LinkResponse removed =
                context.linkService.remove(context.chatId, new RemoveLinkRequest("https://github.com/test/repo"));

        assertEquals("https://github.com/test/repo", removed.url());
        assertEquals(List.of("java"), removed.tags());
        assertEquals(List.of("f1"), removed.filters());

        ListLinksResponse listResponse = context.linkService.list(context.chatId);
        assertEquals(0, listResponse.size());
    }

    @Test
    void remove_shouldThrowWhenLinkNotFound() {
        TestContext context = new TestContext(Optional.empty());

        assertThrows(
                LinkNotFoundException.class,
                () -> context.linkService.remove(
                        context.chatId, new RemoveLinkRequest("https://github.com/test/repo")));
    }

    private static class TestContext {
        private final long chatId = 100L;
        private final InMemoryLinkRepository linkRepository;
        private final LinkService linkService;

        private TestContext(Optional<Instant> updatedAt) {
            InMemoryChatRepository chatRepository = new InMemoryChatRepository();
            this.linkRepository = new InMemoryLinkRepository();

            ChatService chatService = new ChatService(chatRepository);
            chatService.register(chatId);

            LinkMetadataService metadataService = new LinkMetadataService(List.of(new FixedSource(updatedAt)));

            this.linkService = new LinkService(linkRepository, chatService, metadataService, new HttpLinkParser());
        }
    }

    private static class FixedSource implements LinkUpdateSource {
        private final Optional<Instant> value;

        private FixedSource(Optional<Instant> value) {
            this.value = value;
        }

        @Override
        public boolean supports(URI uri) {
            return true;
        }

        @Override
        public Optional<Instant> fetchLastUpdated(URI uri) {
            return value;
        }
    }
}
