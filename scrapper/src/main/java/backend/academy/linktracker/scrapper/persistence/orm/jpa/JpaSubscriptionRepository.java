package backend.academy.linktracker.scrapper.persistence.orm.jpa;

import backend.academy.linktracker.scrapper.persistence.orm.entity.SubscriptionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSubscriptionRepository
    extends JpaRepository<SubscriptionEntity, Long> {

    boolean existsByChat_IdAndLink_Id(long chatId, long linkId);

    Optional<SubscriptionEntity> findByChat_IdAndLink_Id(long chatId, long linkId);

    List<SubscriptionEntity> findByChat_IdOrderById(long chatId);

    List<SubscriptionEntity> findByLink_Id(long linkId);
}
