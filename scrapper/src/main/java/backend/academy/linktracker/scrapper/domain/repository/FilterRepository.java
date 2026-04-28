package backend.academy.linktracker.scrapper.domain.repository;

import java.util.List;

public interface FilterRepository {

    void replaceFilters(long subscriptionId, List<String> filters);

    void addFilter(long subscriptionId, String filter);

    void removeFilter(long subscriptionId, String filter);

    List<String> findFilters(long subscriptionId);
}
