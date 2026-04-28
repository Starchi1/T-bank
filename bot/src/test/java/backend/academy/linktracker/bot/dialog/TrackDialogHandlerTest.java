package backend.academy.linktracker.bot.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import backend.academy.linktracker.bot.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.bot.scrapper.dto.LinkResponse;
import backend.academy.linktracker.bot.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.bot.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.state.TrackStateRepository;
import backend.academy.linktracker.bot.util.HttpUrlValidator;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TrackDialogHandlerTest {

    private TrackDialogHandler handler;
    private TrackStateRepository stateRepository;
    private FakeScrapperClient scrapperClient;

    @BeforeEach
    void setUp() {
        stateRepository = new TrackStateRepository();
        scrapperClient = new FakeScrapperClient();

        TelegramMessagesProperties messages = new TelegramMessagesProperties();
        messages.setTrackStart("Пришлите ссылку");
        messages.setTrackAskTags("Пришлите теги");
        messages.setTrackCanceled("Отменено");
        messages.setInvalidLink("Некорректная ссылка");
        messages.setTrackAdded("Ссылка добавлена");
        messages.setAlreadyTracked("Уже отслеживается");
        messages.setChatNotRegistered("Чат не зарегистрирован");
        messages.setTrackAddError("Ошибка добавления");

        handler = new TrackDialogHandler(stateRepository, scrapperClient, messages, new HttpUrlValidator());
    }

    @Test
    void start_shouldCreateDialogState() {
        String result = handler.start(100L);

        assertEquals("Пришлите ссылку", result);
        assertTrue(handler.hasActiveDialog(100L));
    }

    @Test
    void handle_shouldRejectInvalidLinkAtWaitLinkStep() {
        handler.start(100L);

        String result = handler.handle(100L, "not-a-link");

        assertEquals("Некорректная ссылка", result);
        assertTrue(handler.hasActiveDialog(100L));
    }

    @Test
    void handle_shouldMoveToWaitTagsAfterValidLink() {
        handler.start(100L);

        String result = handler.handle(100L, "https://github.com/test/repo");

        assertEquals("Пришлите теги", result);
        assertTrue(handler.hasActiveDialog(100L));
    }

    @Test
    void handle_shouldSendAddRequestAndClearState() {
        handler.start(100L);
        handler.handle(100L, "https://github.com/test/repo");

        String result = handler.handle(100L, "java, backend, java");

        assertEquals("Ссылка добавлена", result);
        assertEquals(1, scrapperClient.addedRequests.size());

        AddLinkRequest request = scrapperClient.addedRequests.getFirst();
        assertEquals("https://github.com/test/repo", request.link());
        assertEquals(List.of("java", "backend"), request.tags());
        assertEquals(List.of(), request.filters());

        assertTrue(stateRepository.get(100L).isEmpty());
    }

    @Test
    void cancel_shouldClearState() {
        handler.start(100L);

        String result = handler.cancel(100L);

        assertEquals("Отменено", result);
        assertTrue(stateRepository.get(100L).isEmpty());
    }

    private static class FakeScrapperClient implements ScrapperClient {
        private final List<AddLinkRequest> addedRequests = new ArrayList<>();

        @Override
        public void registerChat(long id) {}

        @Override
        public void deleteChat(long id) {}

        @Override
        public ListLinksResponse listLinks(long chatId) {
            return new ListLinksResponse(List.of(), 0);
        }

        @Override
        public LinkResponse addLink(long chatId, AddLinkRequest request) {
            addedRequests.add(request);
            return new LinkResponse(1L, request.link(), request.tags(), request.filters());
        }

        @Override
        public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
            return new LinkResponse(1L, request.link(), List.of(), List.of());
        }
    }
}
