package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.store.LinkKind;
import java.net.URI;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class LinkParser {

    public record GithubRef(String owner, String repo) {}

    public record StackoverflowRef(long questionId) {}

    public LinkKind kind(URI uri) {
        if (parseGithub(uri).isPresent()) return LinkKind.GITHUB_REPO;
        if (parseStackoverflow(uri).isPresent()) return LinkKind.STACKOVERFLOW_QUESTION;
        return LinkKind.UNKNOWN;
    }

    public Optional<GithubRef> parseGithub(URI uri) {
        if (uri.getHost() == null) return Optional.empty();
        if (!uri.getHost().toLowerCase().endsWith("github.com")) return Optional.empty();

        String[] seg = uri.getPath() == null ? new String[0] : uri.getPath().split("/");
        if (seg.length < 3) return Optional.empty();

        String owner = seg[1];
        String repo = seg[2];
        if (repo.endsWith(".git")) repo = repo.substring(0, repo.length() - 4);
        if (owner.isBlank() || repo.isBlank()) return Optional.empty();

        return Optional.of(new GithubRef(owner, repo));
    }

    public Optional<StackoverflowRef> parseStackoverflow(URI uri) {
        if (uri.getHost() == null) return Optional.empty();
        if (!uri.getHost().toLowerCase().contains("stackoverflow.com")) return Optional.empty();

        String[] seg = uri.getPath() == null ? new String[0] : uri.getPath().split("/");

        if (seg.length >= 3 && "questions".equals(seg[1])) {
            return parseLong(seg[2]).map(StackoverflowRef::new);
        }

        if (seg.length >= 3 && "q".equals(seg[1])) {
            return parseLong(seg[2]).map(StackoverflowRef::new);
        }
        return Optional.empty();
    }

    private static Optional<Long> parseLong(String s) {
        try {
            return Optional.of(Long.parseLong(s));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
