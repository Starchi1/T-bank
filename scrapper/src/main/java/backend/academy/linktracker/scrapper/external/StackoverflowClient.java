package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class StackoverflowClient {

    private final StackoverflowProperties props;

    private final RestClient client =
            RestClient.builder().baseUrl("https://api.stackexchange.com/2.3").build();

    record QuestionResponse(List<Item> items) {
        record Item(@JsonProperty("last_activity_date") long lastActivityDate) {}
    }

    public Optional<Instant> fetchLastActivity(long questionId) {
        try {
            QuestionResponse resp = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/questions/{id}")
                            .queryParam("site", "stackoverflow")
                            .queryParam("key", props.getKey())
                            .queryParam("access_token", props.getAccessToken())
                            .build(questionId))
                    .retrieve()
                    .body(QuestionResponse.class);

            if (resp == null || resp.items() == null || resp.items().isEmpty()) return Optional.empty();

            long epoch = resp.items().getFirst().lastActivityDate();
            return Optional.of(Instant.ofEpochSecond(epoch));
        } catch (Exception e) {
            log.warn("so_fetch_failed questionId={}", questionId, e);
            return Optional.empty();
        }
    }
}
