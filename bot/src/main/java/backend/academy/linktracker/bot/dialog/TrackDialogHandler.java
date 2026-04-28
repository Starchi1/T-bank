package backend.academy.linktracker.bot.dialog;

import backend.academy.linktracker.bot.properties.TelegramMessagesProperties;
import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import backend.academy.linktracker.bot.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.bot.state.TrackState;
import backend.academy.linktracker.bot.state.TrackStateRepository;
import backend.academy.linktracker.bot.state.TrackStep;
import backend.academy.linktracker.bot.util.HttpUrlValidator;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class TrackDialogHandler {

    private final TrackStateRepository stateRepository;
    private final ScrapperClient scrapperClient;
    private final TelegramMessagesProperties messages;
    private final HttpUrlValidator httpUrlValidator;

    public TrackDialogHandler(
            TrackStateRepository stateRepository,
            ScrapperClient scrapperClient,
            TelegramMessagesProperties messages,
            HttpUrlValidator httpUrlValidator) {
        this.stateRepository = stateRepository;
        this.scrapperClient = scrapperClient;
        this.messages = messages;
        this.httpUrlValidator = httpUrlValidator;
    }

    public boolean hasActiveDialog(long chatId) {
        return stateRepository.get(chatId).isPresent();
    }

    public String start(long chatId) {
        stateRepository.put(chatId, new TrackState(TrackStep.WAIT_LINK, null));
        return messages.getTrackStart();
    }

    public String cancel(long chatId) {
        stateRepository.clear(chatId);
        return messages.getTrackCanceled();
    }

    public void clear(long chatId) {
        stateRepository.clear(chatId);
    }

    public String handle(long chatId, String text) {
        TrackState state = stateRepository.get(chatId).orElseThrow();

        return switch (state.step()) {
            case WAIT_LINK -> handleWaitLink(chatId, text);
            case WAIT_TAGS -> handleWaitTags(chatId, text, state.link());
        };
    }

    private String handleWaitLink(long chatId, String text) {
        if (!httpUrlValidator.isValid(text)) {
            return messages.getInvalidLink();
        }

        stateRepository.put(chatId, new TrackState(TrackStep.WAIT_TAGS, text));
        return messages.getTrackAskTags();
    }

    private String handleWaitTags(long chatId, String text, String link) {
        List<String> tags = parseTags(text);

        try {
            scrapperClient.addLink(chatId, new AddLinkRequest(link, tags, Collections.emptyList()));
            stateRepository.clear(chatId);
            return messages.getTrackAdded();
        } catch (HttpClientErrorException.Conflict e) {
            stateRepository.clear(chatId);
            return messages.getAlreadyTracked();
        } catch (HttpClientErrorException.NotFound e) {
            stateRepository.clear(chatId);
            return messages.getChatNotRegistered();
        } catch (Exception e) {
            stateRepository.clear(chatId);
            return messages.getTrackAddError();
        }
    }

    private static List<String> parseTags(String text) {
        String value = text == null ? "" : text.trim();

        if (value.isBlank() || "-".equals(value)) {
            return Collections.emptyList();
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .distinct()
                .toList();
    }
}
