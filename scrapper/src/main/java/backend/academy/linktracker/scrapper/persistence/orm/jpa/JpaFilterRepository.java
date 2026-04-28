package backend.academy.linktracker.scrapper.persistence.orm.jpa;

import backend.academy.linktracker.scrapper.persistence.orm.entity.FilterEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaFilterRepository extends JpaRepository<FilterEntity, Long> {

    Optional<FilterEntity> findByName(String name);
}
