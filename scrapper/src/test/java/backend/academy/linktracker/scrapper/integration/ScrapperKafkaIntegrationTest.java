package backend.academy.linktracker.scrapper.integration;

import backend.academy.linktracker.scrapper.bot.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.KafkaTopicsProperties;
import backend.academy.linktracker.scrapper.service.UpdateSender;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers
@SpringBootTest
class ScrapperKafkaIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("app.notifications.transport", () -> "kafka");
        registry.add("app.kafka.topics.notifications", () -> "scrapper.link-updates");

        registry.add(
            "spring.kafka.producer.key-serializer",
            () -> "org.apache.kafka.common.serialization.StringSerializer"
        );
        registry.add(
            "spring.kafka.producer.value-serializer",
            () -> "org.springframework.kafka.support.serializer.JacksonJsonSerializer"
        );
    }

    @Autowired
    private UpdateSender updateSender;

    @Autowired
    private KafkaTopicsProperties kafkaTopicsProperties;

    @Test
    @Timeout(30)
    void shouldPublishUpdateToKafka() {
        Map<String, Object> props = Map.of(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
            ConsumerConfig.GROUP_ID_CONFIG, "scrapper-test-group",
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class
        );

        JacksonJsonDeserializer<LinkUpdate> valueDeserializer =
            new JacksonJsonDeserializer<>(LinkUpdate.class, false)
                .trustedPackages("*");

        var consumerFactory = new DefaultKafkaConsumerFactory<String, LinkUpdate>(
            props,
            new StringDeserializer(),
            valueDeserializer
        );

        try (var consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(List.of(kafkaTopicsProperties.getNotifications()));

            LinkUpdate expected = new LinkUpdate(
                1L,
                "https://github.com/example/repo",
                "description",
                List.of(10L, 20L)
            );

            updateSender.send(expected);

            ConsumerRecord<String, LinkUpdate> record = null;
            long deadline = System.currentTimeMillis() + 15_000;

            while (System.currentTimeMillis() < deadline && record == null) {
                var records = consumer.poll(Duration.ofMillis(500));
                for (var current : records) {
                    record = current;
                    break;
                }
            }

            assertNotNull(record);
            assertEquals("1", record.key());
            assertEquals(expected.id(), record.value().id());
            assertEquals(expected.url(), record.value().url());
            assertEquals(expected.description(), record.value().description());
            assertEquals(expected.tgChatIds(), record.value().tgChatIds());
        }
    }
}
