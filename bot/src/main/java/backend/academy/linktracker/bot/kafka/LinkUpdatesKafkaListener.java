package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.BotUpdateReceiver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notifications", name = "transport", havingValue = "kafka", matchIfMissing = true)
public class LinkUpdatesKafkaListener {

    private final BotUpdateReceiver botUpdateReceiver;

    @KafkaListener(topics = "${app.kafka.topics.notifications}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(LinkUpdate update) {
        log.info(
                "bot_kafka_update_received id={} url={} chats={}",
                update.id(),
                update.url(),
                update.tgChatIds() == null ? 0 : update.tgChatIds().size());

        botUpdateReceiver.receive(update);
    }
}
