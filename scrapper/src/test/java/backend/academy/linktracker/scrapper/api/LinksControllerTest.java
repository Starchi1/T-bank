package backend.academy.linktracker.scrapper.api;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import backend.academy.linktracker.scrapper.api.error.ApiExceptionHandler;
import backend.academy.linktracker.scrapper.external.LinkMetadataService;
import backend.academy.linktracker.scrapper.external.LinkUpdateSource;
import backend.academy.linktracker.scrapper.parser.HttpLinkParser;
import backend.academy.linktracker.scrapper.repository.memory.InMemoryChatRepository;
import backend.academy.linktracker.scrapper.repository.memory.InMemoryLinkRepository;
import backend.academy.linktracker.scrapper.service.ChatService;
import backend.academy.linktracker.scrapper.service.LinkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class LinksControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LinkService linkService;

    @BeforeEach
    void setUp() {
        InMemoryChatRepository chatRepository = new InMemoryChatRepository();
        InMemoryLinkRepository linkRepository = new InMemoryLinkRepository();

        ChatService chatService = new ChatService(chatRepository);
        chatService.register(123L);

        LinkMetadataService metadataService = new LinkMetadataService(List.of(new EmptySource()));

        linkService = new LinkService(linkRepository, chatService, metadataService, new HttpLinkParser());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new LinksController(linkService))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void list_shouldReturnEmptyArrayWhenNoLinks() throws Exception {
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 123L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(0))
                .andExpect(jsonPath("$.links").isArray())
                .andExpect(jsonPath("$.links").isEmpty());
    }

    @Test
    void add_shouldReturnValidationErrorWhenLinkIsBlank() throws Exception {
        String body = """
                {
                  "link": "   ",
                  "tags": ["java"],
                  "filters": []
                }
                """;

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 123L)
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void add_shouldCreateLink() throws Exception {
        String body = """
                {
                  "link": "https://github.com/test/repo",
                  "tags": ["java", "backend"],
                  "filters": ["f1"]
                }
                """;

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 123L)
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.url").value("https://github.com/test/repo"))
                .andExpect(jsonPath("$.tags[0]").value("java"))
                .andExpect(jsonPath("$.filters[0]").value("f1"));
    }

    @Test
    void add_shouldReturnConflictWhenLinkAlreadyTracked() throws Exception {
        linkService.add(
                123L,
                new backend.academy.linktracker.scrapper.api.dto.AddLinkRequest(
                        "https://github.com/test/repo", List.of("java"), List.of()));

        String body = """
                {
                  "link": "https://github.com/test/repo",
                  "tags": ["java"],
                  "filters": []
                }
                """;

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 123L)
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LINK_ALREADY_TRACKED"));
    }

    @Test
    void remove_shouldDeleteLink() throws Exception {
        linkService.add(
                123L,
                new backend.academy.linktracker.scrapper.api.dto.AddLinkRequest(
                        "https://github.com/test/repo", List.of("java"), List.of("f1")));

        String body = """
                {
                  "link": "https://github.com/test/repo"
                }
                """;

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 123L)
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://github.com/test/repo"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void remove_shouldReturnNotFoundWhenLinkDoesNotExist() throws Exception {
        String body = """
                {
                  "link": "https://github.com/test/repo"
                }
                """;

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 123L)
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LINK_NOT_FOUND"));
    }

    private static class EmptySource implements LinkUpdateSource {
        @Override
        public boolean supports(URI uri) {
            return true;
        }

        @Override
        public Optional<Instant> fetchLastUpdated(URI uri) {
            return Optional.empty();
        }
    }
}
