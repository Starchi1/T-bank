package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@NoArgsConstructor
@EqualsAndHashCode
@ConfigurationProperties(prefix = "app.kafka.topics")
public class KafkaTopicsProperties {
    @NotBlank
    private String notifications = "scrapper.link-updates";
}
