package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.KafkaTopicsProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notifications", name = "transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaUpdateSender implements UpdateSender {
    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final KafkaTopicsProperties kafkaTopicsProperties;

    @Override
    public void send(LinkUpdate update) {
        String key = String.valueOf(update.id());

        kafkaTemplate
                .send(kafkaTopicsProperties.getNotifications(), key, update)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error(
                                "kafka_send_failed topic={} key={} url={}",
                                kafkaTopicsProperties.getNotifications(),
                                key,
                                update.url(),
                                exception);
                        return;
                    }

                    log.info(
                            "kafka_send_success topic={} partition={} offset={} key={} url={}",
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            key,
                            update.url());
                });
    }

    @Override
    public void sendFailureReport(long chatId, String description) {
        send(new LinkUpdate(0L, "failure-report", description, List.of(chatId)));
    }
}
