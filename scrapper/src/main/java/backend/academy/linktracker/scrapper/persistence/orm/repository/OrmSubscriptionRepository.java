package backend.academy.linktracker.scrapper.persistence.orm.repository;

import backend.academy.linktracker.scrapper.domain.model.Subscription;
import backend.academy.linktracker.scrapper.domain.model.SubscriptionView;
import backend.academy.linktracker.scrapper.domain.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.persistence.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.persistence.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.persistence.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaChatRepository;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaLinkRepository;
import backend.academy.linktracker.scrapper.persistence.orm.jpa.JpaSubscriptionRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.persistence",
    name = "access-type",
    havingValue = "ORM"
)
public class OrmSubscriptionRepository implements SubscriptionRepository {

    private final JpaSubscriptionRepository subscriptionRepository;
    private final JpaChatRepository chatRepository;
    private final JpaLinkRepository linkRepository;

    @Override
    public boolean exists(long chatId, long linkId) {
        return subscriptionRepository.existsByChat_IdAndLink_Id(chatId, linkId);
    }

    @Override
    public Subscription create(long chatId, long linkId) {
        ChatEntity chatEntity = chatRepository.findById(chatId).orElseThrow();
        LinkEntity linkEntity = linkRepository.findById(linkId).orElseThrow();

        SubscriptionEntity entity = new SubscriptionEntity();
        entity.setChat(chatEntity);
        entity.setLink(linkEntity);
        entity.setCreatedAt(Instant.now());

        SubscriptionEntity saved = subscriptionRepository.save(entity);

        return new Subscription(
            saved.getId(),
            saved.getChat().getId(),
            saved.getLink().getId(),
            saved.getCreatedAt()
        );
    }

    @Override
    public void delete(long chatId, long linkId) {
        subscriptionRepository.findByChat_IdAndLink_Id(chatId, linkId)
            .ifPresent(subscriptionRepository::delete);
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId) {
        return subscriptionRepository.findByChat_IdAndLink_Id(chatId, linkId)
            .map(entity -> new Subscription(
                entity.getId(),
                entity.getChat().getId(),
                entity.getLink().getId(),
                entity.getCreatedAt()
            ));
    }

    @Override
    public List<SubscriptionView> findByChatId(long chatId) {
        return subscriptionRepository.findByChat_IdOrderById(chatId)
            .stream()
            .map(entity -> new SubscriptionView(
                entity.getId(),
                entity.getLink().getId(),
                entity.getLink().getUrl()
            ))
            .toList();
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return subscriptionRepository.findByLink_Id(linkId)
            .stream()
            .map(entity -> entity.getChat().getId())
            .sorted()
            .toList();
    }
}
