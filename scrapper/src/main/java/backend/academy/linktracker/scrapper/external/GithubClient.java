package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClient {

    private final GithubProperties props;

    private final RestClient client = RestClient.builder()
            .baseUrl("https://api.github.com")
            .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
            .build();

    record RepoResponse(
            @JsonProperty("pushed_at") OffsetDateTime pushedAt,
            @JsonProperty("updated_at") OffsetDateTime updatedAt) {}

    public Optional<Instant> fetchUpdatedAt(String owner, String repo) {
        try {
            RepoResponse resp = client.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .headers(h -> {
                        if (props.getToken() != null && !props.getToken().isBlank()) {
                            h.setBearerAuth(props.getToken());
                        }
                    })
                    .retrieve()
                    .body(RepoResponse.class);

            if (resp == null) return Optional.empty();

            OffsetDateTime best = resp.pushedAt() != null ? resp.pushedAt() : resp.updatedAt();
            return best == null ? Optional.empty() : Optional.of(best.toInstant());
        } catch (Exception e) {
            log.warn("github_fetch_failed owner={} repo={}", owner, repo, e);
            return Optional.empty();
        }
    }
}
