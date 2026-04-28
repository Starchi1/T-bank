package backend.academy.linktracker.scrapper.domain.repository;

import backend.academy.linktracker.scrapper.domain.model.Subscription;
import backend.academy.linktracker.scrapper.domain.model.SubscriptionView;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {
    boolean exists(long chatId, long linkId);

    Subscription create(long chatId, long linkId);

    void delete(long chatId, long linkId);

    Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId);

    List<SubscriptionView> findByChatId(long chatId);

    List<Long> findChatIdsByLinkId(long linkId);
}
