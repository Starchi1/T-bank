package backend.academy.linktracker.scrapper.external;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class StackoverflowLinkUpdateSource implements LinkUpdateSource {

    private final StackoverflowClient stackoverflowClient;

    public StackoverflowLinkUpdateSource(StackoverflowClient stackoverflowClient) {
        this.stackoverflowClient = stackoverflowClient;
    }

    @Override
    public boolean supports(URI uri) {
        return parseQuestion(uri).isPresent();
    }

    @Override
    public Optional<Instant> fetchLatestEventTime(URI uri) {
        return parseQuestion(uri).flatMap(stackoverflowClient::fetchLatestEventTime);
    }

    @Override
    public List<ExternalUpdate> fetchUpdatesSince(URI uri, Instant since) {
        return parseQuestion(uri)
                .map(questionId -> stackoverflowClient.fetchUpdatesSince(questionId, since))
                .orElse(List.of());
    }

    private Optional<Long> parseQuestion(URI uri) {
        if (uri.getHost() == null || !uri.getHost().toLowerCase().contains("stackoverflow.com")) {
            return Optional.empty();
        }

        String[] segments =
                uri.getPath() == null ? new String[0] : uri.getPath().split("/");

        if (segments.length >= 3 && "questions".equals(segments[1])) {
            return parseLong(segments[2]);
        }

        if (segments.length >= 3 && "q".equals(segments[1])) {
            return parseLong(segments[2]);
        }

        return Optional.empty();
    }

    private Optional<Long> parseLong(String value) {
        try {
            return Optional.of(Long.parseLong(value));
        } catch (Exception exception) {
            return Optional.empty();
        }
    }
}
