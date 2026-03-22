package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class GithubClient {

    private final GithubProperties properties;
    private final RestClient client;

    public GithubClient(GithubProperties properties) {
        this.properties = properties;
        this.client = RestClient.builder()
            .baseUrl(properties.getBaseUrl())
            .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
            .build();
    }

    public Optional<Instant> fetchUpdatedAt(String owner, String repo) {
        try {
            RepoResponse response = client.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .headers(headers -> {
                    if (properties.getToken() != null
                        && !properties.getToken().isBlank()) {
                        headers.setBearerAuth(properties.getToken());
                    }
                })
                .retrieve()
                .body(RepoResponse.class);

            if (response == null) {
                return Optional.empty();
            }

            OffsetDateTime updatedAt = response.pushedAt() != null
                ? response.pushedAt()
                : response.updatedAt();

            return updatedAt == null
                ? Optional.empty()
                : Optional.of(updatedAt.toInstant());
        } catch (Exception exception) {
            log.warn("github_fetch_failed owner={} repo={}", owner, repo, exception);
            return Optional.empty();
        }
    }

    private record RepoResponse(
        @JsonProperty("pushed_at") OffsetDateTime pushedAt,
        @JsonProperty("updated_at") OffsetDateTime updatedAt
    ) {
    }
}
