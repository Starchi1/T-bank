package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.store.LinkKind;
import java.net.URI;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkMetadataService {

    private final LinkParser parser;
    private final GithubClient github;
    private final StackoverflowClient so;

    public Optional<Instant> fetchLastUpdated(URI uri) {
        LinkKind kind = parser.kind(uri);

        return switch (kind) {
            case GITHUB_REPO -> parser.parseGithub(uri).flatMap(ref -> github.fetchUpdatedAt(ref.owner(), ref.repo()));
            case STACKOVERFLOW_QUESTION ->
                parser.parseStackoverflow(uri).flatMap(ref -> so.fetchLastActivity(ref.questionId()));
            default -> Optional.empty();
        };
    }
}
