package backend.academy.linktracker.scrapper.persistence.orm.jpa;

import backend.academy.linktracker.scrapper.persistence.orm.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {
}
