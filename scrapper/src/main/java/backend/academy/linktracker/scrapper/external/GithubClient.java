package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.util.PreviewUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class GithubClient {

    private static final String API_VERSION = "2022-11-28";

    private final GithubProperties properties;
    private final RestClient client;

    public GithubClient(GithubProperties properties) {
        this.properties = properties;
        this.client = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", API_VERSION)
                .build();
    }

    public Optional<Instant> fetchLatestEventTime(String owner, String repo) {
        try {
            List<IssueResponse> items = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repo}/issues")
                            .queryParam("state", "all")
                            .queryParam("sort", "created")
                            .queryParam("direction", "desc")
                            .queryParam("per_page", 1)
                            .build(owner, repo))
                    .headers(this::applyAuth)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<IssueResponse>>() {});

            if (items == null || items.isEmpty() || items.getFirst().createdAt() == null) {
                return Optional.empty();
            }

            return Optional.of(items.getFirst().createdAt().toInstant());
        } catch (Exception exception) {
            log.warn("github_latest_event_failed owner={} repo={}", owner, repo, exception);
            return Optional.empty();
        }
    }

    public List<ExternalUpdate> fetchUpdatesSince(String owner, String repo, Instant since) {
        List<ExternalUpdate> result = new ArrayList<>();
        int page = 1;

        try {
            while (true) {
                final int currentPage = page;

                List<IssueResponse> items = client.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/repos/{owner}/{repo}/issues")
                                .queryParam("state", "all")
                                .queryParam("sort", "created")
                                .queryParam("direction", "desc")
                                .queryParam("per_page", 100)
                                .queryParam("page", currentPage)
                                .build(owner, repo))
                        .headers(this::applyAuth)
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<IssueResponse>>() {});

                if (items == null || items.isEmpty()) {
                    break;
                }

                boolean hasNewerItems = false;

                for (IssueResponse item : items) {
                    if (item.createdAt() == null) {
                        continue;
                    }

                    Instant createdAt = item.createdAt().toInstant();
                    if (createdAt.isAfter(since)) {
                        hasNewerItems = true;
                        result.add(toExternalUpdate(item));
                    }
                }

                Instant oldestOnPage = items.stream()
                        .map(IssueResponse::createdAt)
                        .filter(value -> value != null)
                        .map(OffsetDateTime::toInstant)
                        .min(Comparator.naturalOrder())
                        .orElse(Instant.EPOCH);

                if (!hasNewerItems || !oldestOnPage.isAfter(since)) {
                    break;
                }

                page++;
            }
        } catch (Exception exception) {
            log.warn("github_fetch_updates_failed owner={} repo={}", owner, repo, exception);
            throw exception;
        }

        return result.stream()
                .sorted(Comparator.comparing(ExternalUpdate::createdAt))
                .toList();
    }

    private ExternalUpdate toExternalUpdate(IssueResponse item) {
        String author = item.user() == null || item.user().login() == null
                ? "unknown"
                : item.user().login();

        String preview = PreviewUtils.toPreview(item.body());

        UpdateType type = item.pullRequest() == null ? UpdateType.GITHUB_ISSUE : UpdateType.GITHUB_PULL_REQUEST;

        return new ExternalUpdate(
                item.createdAt().toInstant(),
                item.title() == null || item.title().isBlank() ? "Без названия" : item.title(),
                author,
                preview,
                item.htmlUrl() == null ? "" : item.htmlUrl(),
                type);
    }

    private void applyAuth(HttpHeaders headers) {
        if (properties.getToken() != null && !properties.getToken().isBlank()) {
            headers.setBearerAuth(properties.getToken());
        }
    }

    private record IssueResponse(
            String title,
            String body,
            @JsonProperty("html_url") String htmlUrl,
            @JsonProperty("created_at") OffsetDateTime createdAt,
            User user,
            @JsonProperty("pull_request") PullRequestMarker pullRequest) {}

    private record User(String login) {}

    private record PullRequestMarker(String url) {}
}
