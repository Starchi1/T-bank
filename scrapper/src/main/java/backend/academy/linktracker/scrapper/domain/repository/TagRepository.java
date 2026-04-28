package backend.academy.linktracker.scrapper.domain.repository;

import java.util.List;

public interface TagRepository {
    void replaceTags(long subscriptionId, List<String> tags);

    void addTag(long subscriptionId, String tag);

    void removeTag(long subscriptionId, String tag);

    List<String> findTags(long subscriptionId);
}
