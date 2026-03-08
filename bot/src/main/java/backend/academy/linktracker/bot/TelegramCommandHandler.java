package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import backend.academy.linktracker.bot.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.bot.scrapper.dto.LinkResponse;
import backend.academy.linktracker.bot.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.state.TrackState;
import backend.academy.linktracker.bot.state.TrackStateRepository;
import backend.academy.linktracker.bot.state.TrackStep;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramCommandHandler {

    private final TelegramBot bot;
    private final ScrapperClient scrapperClient;
    private final TrackStateRepository stateRepo;

    public void handle(Update update) {
        if (update == null || update.message() == null || update.message().text() == null) {
            return;
        }

        long chatId = update.message().chat().id();
        String text = update.message().text().trim();

        if (text.isBlank()) {
            return;
        }

        if (text.startsWith("/") && stateRepo.get(chatId).isPresent() && !text.startsWith("/cancel")) {
            stateRepo.clear(chatId);
        }

        if (text.startsWith("/")) {
            handleCommand(chatId, text);
        } else {
            handleDialogInput(chatId, text);
        }
    }

    private void handleCommand(long chatId, String text) {
        String cmd = text.split("\\s+")[0].split("@")[0];
        String args = text.substring(cmd.length()).trim();

        log.info("telegram_command_received chatId={} cmd={}", chatId, cmd);

        switch (cmd) {
            case "/start" -> {
                safeRegisterChat(chatId);
                bot.execute(new SendMessage(chatId, TelegramMessages.START));
            }
            case "/help" -> bot.execute(new SendMessage(chatId, TelegramMessages.HELP));
            case "/cancel" -> {
                stateRepo.clear(chatId);
                bot.execute(new SendMessage(chatId, TelegramMessages.TRACK_CANCELED));
            }
            case "/track" -> {
                safeRegisterChat(chatId);
                stateRepo.put(chatId, new TrackState(TrackStep.WAIT_LINK, null));
                bot.execute(new SendMessage(chatId, TelegramMessages.TRACK_START));
            }
            case "/untrack" -> {
                safeRegisterChat(chatId);
                if (args.isBlank()) {
                    bot.execute(new SendMessage(chatId, TelegramMessages.UNTRACK_USAGE));
                    return;
                }
                if (!isValidHttpUrl(args)) {
                    bot.execute(new SendMessage(chatId, TelegramMessages.INVALID_LINK));
                    return;
                }
                try {
                    scrapperClient.removeLink(chatId, new RemoveLinkRequest(args));
                    bot.execute(new SendMessage(chatId, TelegramMessages.UNTRACK_DONE));
                } catch (HttpClientErrorException.NotFound e) {
                    bot.execute(new SendMessage(chatId, TelegramMessages.UNTRACK_NOT_FOUND));
                } catch (Exception e) {
                    log.error("untrack_failed chatId={} url={}", chatId, args, e);
                    bot.execute(new SendMessage(chatId, "Ошибка при удалении ссылки."));
                }
            }
            case "/list" -> {
                safeRegisterChat(chatId);
                String tagFilter = args.isBlank() ? null : args;
                try {
                    var resp = scrapperClient.listLinks(chatId);
                    var links = resp.links() == null ? List.<LinkResponse>of() : resp.links();

                    if (tagFilter != null) {
                        String tf = tagFilter.toLowerCase(Locale.ROOT);
                        links = links.stream()
                                .filter(l -> l.tags() != null
                                        && l.tags().stream()
                                                .anyMatch(t -> t != null
                                                        && t.toLowerCase(Locale.ROOT)
                                                                .equals(tf)))
                                .toList();
                    }

                    if (links.isEmpty()) {
                        bot.execute(new SendMessage(chatId, TelegramMessages.LIST_EMPTY));
                        return;
                    }

                    StringBuilder sb = new StringBuilder("Ваши ссылки:\n");
                    int i = 1;
                    for (var l : links) {
                        sb.append(i++).append(") ").append(l.url());
                        if (l.tags() != null && !l.tags().isEmpty()) {
                            sb.append("  [").append(String.join(", ", l.tags())).append("]");
                        }
                        sb.append("\n");
                    }
                    bot.execute(new SendMessage(chatId, sb.toString()));
                } catch (HttpClientErrorException.NotFound e) {
                    bot.execute(new SendMessage(chatId, TelegramMessages.LIST_EMPTY));
                } catch (Exception e) {
                    log.error("list_failed chatId={}", chatId, e);
                    bot.execute(new SendMessage(chatId, "Ошибка при получении списка."));
                }
            }
            default -> bot.execute(new SendMessage(chatId, TelegramMessages.UNKNOWN));
        }
    }

    private void handleDialogInput(long chatId, String text) {
        var stateOpt = stateRepo.get(chatId);
        if (stateOpt.isEmpty()) {
            return;
        }

        TrackState state = stateOpt.orElseThrow();

        switch (state.step()) {
            case WAIT_LINK -> {
                if (!isValidHttpUrl(text)) {
                    bot.execute(new SendMessage(chatId, TelegramMessages.INVALID_LINK));
                    return;
                }
                stateRepo.put(chatId, new TrackState(TrackStep.WAIT_TAGS, text));
                bot.execute(new SendMessage(chatId, TelegramMessages.TRACK_ASK_TAGS));
            }
            case WAIT_TAGS -> {
                String link = state.link();
                List<String> tags = parseTags(text);

                try {
                    scrapperClient.addLink(chatId, new AddLinkRequest(link, tags, Collections.emptyList()));
                    stateRepo.clear(chatId);
                    bot.execute(new SendMessage(chatId, TelegramMessages.TRACK_ADDED));
                } catch (HttpClientErrorException.Conflict e) {
                    stateRepo.clear(chatId);
                    bot.execute(new SendMessage(chatId, TelegramMessages.ALREADY_TRACKED));
                } catch (HttpClientErrorException.NotFound e) {
                    safeRegisterChat(chatId);
                    try {
                        scrapperClient.addLink(chatId, new AddLinkRequest(link, tags, Collections.emptyList()));
                        stateRepo.clear(chatId);
                        bot.execute(new SendMessage(chatId, TelegramMessages.TRACK_ADDED));
                    } catch (HttpClientErrorException.Conflict ex) {
                        stateRepo.clear(chatId);
                        bot.execute(new SendMessage(chatId, TelegramMessages.ALREADY_TRACKED));
                    } catch (Exception ex) {
                        log.error("track_add_retry_failed chatId={} url={}", chatId, link, ex);
                        stateRepo.clear(chatId);
                        bot.execute(new SendMessage(chatId, "Ошибка при добавлении ссылки."));
                    }
                } catch (Exception e) {
                    log.error("track_add_failed chatId={} url={}", chatId, link, e);
                    stateRepo.clear(chatId);
                    bot.execute(new SendMessage(chatId, "Ошибка при добавлении ссылки."));
                }
            }
        }
    }

    private void safeRegisterChat(long chatId) {
        try {
            scrapperClient.registerChat(chatId);
        } catch (HttpClientErrorException.Conflict ignored) {
            // already exists
        } catch (Exception e) {
            log.warn("chat_register_failed chatId={} (ignored)", chatId, e);
        }
    }

    private static boolean isValidHttpUrl(String s) {
        try {
            URI uri = URI.create(s.trim());
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }

    private static List<String> parseTags(String text) {
        String t = text == null ? "" : text.trim();
        if (t.isBlank() || t.equals("-")) {
            return Collections.emptyList();
        }
        return Arrays.stream(t.split(","))
                .map(String::trim)
                .filter(x -> !x.isBlank())
                .distinct()
                .toList();
    }
}
