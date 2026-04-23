package backend.academy.linktracker.scrapper.persistence.orm.jpa;

import backend.academy.linktracker.scrapper.persistence.orm.entity.TagEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaTagRepository extends JpaRepository<TagEntity, Long> {

    Optional<TagEntity> findByName(String name);
}
