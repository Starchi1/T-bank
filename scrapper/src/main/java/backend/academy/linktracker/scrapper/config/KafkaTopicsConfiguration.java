package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.properties.KafkaTopicsProperties;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@RequiredArgsConstructor
public class KafkaTopicsConfiguration {
    private final KafkaTopicsProperties kafkaTopicsProperties;

    @Bean
    public NewTopic linkUpdatesTopic() {
        return TopicBuilder.name(kafkaTopicsProperties.getNotifications())
                .partitions(3)
                .replicas(3)
                .build();
    }
}
