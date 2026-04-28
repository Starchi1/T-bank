package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.messages")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class TelegramMessagesProperties {

    @NotEmpty
    private String start;

    @NotEmpty
    private String unknown;

    @NotEmpty
    private String trackStart;

    @NotEmpty
    private String trackAskTags;

    @NotEmpty
    private String trackCanceled;

    @NotEmpty
    private String invalidLink;

    @NotEmpty
    private String alreadyTracked;

    @NotEmpty
    private String trackAdded;

    @NotEmpty
    private String trackAddError;

    @NotEmpty
    private String untrackUsage;

    @NotEmpty
    private String untrackDone;

    @NotEmpty
    private String untrackNotFound;

    @NotEmpty
    private String untrackError;

    @NotEmpty
    private String listEmpty;

    @NotEmpty
    private String listError;

    @NotEmpty
    private String chatNotRegistered;
}
