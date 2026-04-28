package backend.academy.linktracker.bot.integration;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.TelegramMessageSender;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

@Testcontainers
@SpringBootTest
class BotKafkaListenerIntegrationTest {

    @Container
    static KafkaContainer kafka =
        new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.1"));

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.producer.key-serializer",
            () -> "org.apache.kafka.common.serialization.StringSerializer");
        registry.add("spring.kafka.producer.value-serializer",
            () -> "org.springframework.kafka.support.serializer.JsonSerializer");
        registry.add("spring.kafka.consumer.key-deserializer",
            () -> "org.apache.kafka.common.serialization.StringDeserializer");
        registry.add("spring.kafka.consumer.value-deserializer",
            () -> "org.springframework.kafka.support.serializer.JsonDeserializer");
        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages",
            () -> "backend.academy.linktracker.bot.api.dto,backend.academy.linktracker.scrapper.bot.dto");
        registry.add("spring.kafka.consumer.properties.spring.json.value.default.type",
            () -> "backend.academy.linktracker.bot.api.dto.LinkUpdate");

        registry.add("app.notifications.transport", () -> "kafka");
        registry.add("app.kafka.topics.notifications", () -> "scrapper.link-updates");
        registry.add("spring.kafka.consumer.group-id", () -> "bot-test-group");
    }

    @Autowired
    private KafkaTemplate<String, LinkUpdate> kafkaTemplate;

    @MockitoBean
    private TelegramMessageSender telegramMessageSender;

    @Test
    void shouldConsumeKafkaMessageAndNotifyTelegramChats() {
        LinkUpdate update = new LinkUpdate(
            10L,
            "https://stackoverflow.com/questions/123",
            "Новый ответ",
            List.of(11L, 22L)
        );

        kafkaTemplate.send("scrapper.link-updates", "10", update);

        await().untilAsserted(() -> {
            verify(telegramMessageSender, atLeastOnce()).send(11L, contains(update.url()));
            verify(telegramMessageSender, atLeastOnce()).send(22L, contains(update.url()));
        });
    }
}
