package backend.academy.linktracker.scrapper.persistence.orm.repository;

import backend.academy.linktracker.scrapper.domain.repository.TagRepository;
import backend.academy.linktracker.scrapper.persistence.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.persistence.orm.entity.TagEntity;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaSubscriptionRepository;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaTagRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "ORM"
)
public class OrmTagRepository implements TagRepository {

    private final JpaSubscriptionRepository subscriptionRepository;
    private final JpaTagRepository tagRepository;

    @Override
    @Transactional
    public void replaceTags(long subscriptionId, List<String> tags) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getTags().clear();

        for (String tag : tags) {
            subscription.getTags().add(resolveTag(tag));
        }

        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void addTag(long subscriptionId, String tag) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getTags().add(resolveTag(tag));
        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void removeTag(long subscriptionId, String tag) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getTags().removeIf(entity -> entity.getName().equals(tag));
        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findTags(long subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        return subscription.getTags()
            .stream()
            .map(TagEntity::getName)
            .sorted()
            .toList();
    }

    private TagEntity resolveTag(String name) {
        return tagRepository.findByName(name)
            .orElseGet(() -> {
                TagEntity entity = new TagEntity();
                entity.setName(name);
                return tagRepository.save(entity);
            });
    }
}
