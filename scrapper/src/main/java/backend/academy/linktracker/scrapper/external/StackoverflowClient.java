package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class StackoverflowClient {

    private final StackoverflowProperties properties;
    private final RestClient client;

    public StackoverflowClient(StackoverflowProperties properties) {
        this.properties = properties;
        this.client = RestClient.builder()
            .baseUrl(properties.getBaseUrl())
            .build();
    }

    public Optional<Instant> fetchLastActivity(long questionId) {
        try {
            QuestionResponse response = client.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow");

                    if (hasText(properties.getKey())) {
                        builder.queryParam("key", properties.getKey());
                    }

                    if (hasText(properties.getAccessToken())) {
                        builder.queryParam("access_token", properties.getAccessToken());
                    }

                    return builder.build(questionId);
                })
                .retrieve()
                .body(QuestionResponse.class);

            if (response == null
                || response.items() == null
                || response.items().isEmpty()) {
                return Optional.empty();
            }

            long epoch = response.items().getFirst().lastActivityDate();
            return Optional.of(Instant.ofEpochSecond(epoch));
        } catch (Exception exception) {
            log.warn("so_fetch_failed questionId={}", questionId, exception);
            return Optional.empty();
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record QuestionResponse(List<Item> items) {

        private record Item(
            @JsonProperty("last_activity_date") long lastActivityDate
        ) {
        }
    }
}
