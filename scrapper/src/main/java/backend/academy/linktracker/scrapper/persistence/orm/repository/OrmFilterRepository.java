package backend.academy.linktracker.scrapper.persistence.orm.repository;

import backend.academy.linktracker.scrapper.domain.repository.FilterRepository;
import backend.academy.linktracker.scrapper.persistence.orm.entity.FilterEntity;
import backend.academy.linktracker.scrapper.persistence.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaFilterRepository;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaSubscriptionRepository;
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
public class OrmFilterRepository implements FilterRepository {

    private final JpaSubscriptionRepository subscriptionRepository;
    private final JpaFilterRepository filterRepository;

    @Override
    @Transactional
    public void replaceFilters(long subscriptionId, List<String> filters) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getFilters().clear();

        for (String filter : filters) {
            subscription.getFilters().add(resolveFilter(filter));
        }

        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void addFilter(long subscriptionId, String filter) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getFilters().add(resolveFilter(filter));
        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void removeFilter(long subscriptionId, String filter) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        subscription.getFilters().removeIf(entity -> entity.getName().equals(filter));
        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findFilters(long subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository
            .findById(subscriptionId)
            .orElseThrow();

        return subscription.getFilters()
            .stream()
            .map(FilterEntity::getName)
            .sorted()
            .toList();
    }

    private FilterEntity resolveFilter(String name) {
        return filterRepository.findByName(name)
            .orElseGet(() -> {
                FilterEntity entity = new FilterEntity();
                entity.setName(name);
                return filterRepository.save(entity);
            });
    }
}
