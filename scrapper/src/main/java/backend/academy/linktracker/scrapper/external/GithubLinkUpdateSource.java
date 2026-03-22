package backend.academy.linktracker.scrapper.external;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class GithubLinkUpdateSource implements LinkUpdateSource {

    private final GithubClient githubClient;

    public GithubLinkUpdateSource(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    @Override
    public boolean supports(URI uri) {
        return parseGithub(uri).isPresent();
    }

    @Override
    public Optional<Instant> fetchLastUpdated(URI uri) {
        return parseGithub(uri)
            .flatMap(ref -> githubClient.fetchUpdatedAt(ref.owner(), ref.repo()));
    }

    private Optional<GithubRef> parseGithub(URI uri) {
        if (uri.getHost() == null
            || !uri.getHost().toLowerCase().endsWith("github.com")) {
            return Optional.empty();
        }

        String[] segments = uri.getPath() == null
            ? new String[0]
            : uri.getPath().split("/");

        if (segments.length < 3) {
            return Optional.empty();
        }

        String owner = segments[1];
        String repo = segments[2];

        if (repo.endsWith(".git")) {
            repo = repo.substring(0, repo.length() - 4);
        }

        if (owner.isBlank() || repo.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(new GithubRef(owner, repo));
    }

    private record GithubRef(String owner, String repo) {
    }
}
