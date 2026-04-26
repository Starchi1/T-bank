package backend.academy.linktracker.scrapper.external;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.util.PreviewUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class StackoverflowClient {

    private final StackoverflowProperties properties;
    private final RestClient client;

    public StackoverflowClient(StackoverflowProperties properties) {
        this.properties = properties;
        this.client = RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    public Optional<Instant> fetchLatestEventTime(long questionId) {
        try {
            Optional<Instant> latestAnswer = fetchLatestAnswerTime(questionId);
            Optional<Instant> latestQuestionComment = fetchLatestQuestionCommentTime(questionId);
            Optional<Instant> latestAnswerComment = fetchLatestAnswerCommentTime(questionId);

            return List.of(latestAnswer, latestQuestionComment, latestAnswerComment).stream()
                    .flatMap(Optional::stream)
                    .max(Comparator.naturalOrder());
        } catch (Exception exception) {
            log.warn("so_latest_event_failed questionId={}", questionId, exception);
            return Optional.empty();
        }
    }

    public List<ExternalUpdate> fetchUpdatesSince(long questionId, Instant since) {
        try {
            String title = fetchQuestionTitle(questionId).orElse("StackOverflow question #" + questionId);

            List<ExternalUpdate> result = new ArrayList<>();
            result.addAll(fetchAnswers(questionId, since, title));
            result.addAll(fetchQuestionComments(questionId, since, title));
            result.addAll(fetchAnswerComments(questionId, since, title));

            return result.stream()
                    .sorted(Comparator.comparing(ExternalUpdate::createdAt))
                    .toList();
        } catch (Exception exception) {
            log.warn("so_fetch_updates_failed questionId={}", questionId, exception);
            throw exception;
        }
    }

    private Optional<String> fetchQuestionTitle(long questionId) {
        QuestionsResponse response = client.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/questions/{id}").queryParam("site", "stackoverflow");
                    applyAuth(builder);
                    return builder.build(questionId);
                })
                .retrieve()
                .body(QuestionsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(response.items().getFirst().title());
    }

    private Optional<Instant> fetchLatestAnswerTime(long questionId) {
        AnswersResponse response = client.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/questions/{id}/answers")
                            .queryParam("site", "stackoverflow")
                            .queryParam("sort", "creation")
                            .queryParam("order", "desc")
                            .queryParam("pagesize", 1);
                    applyAuth(builder);
                    return builder.build(questionId);
                })
                .retrieve()
                .body(AnswersResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(Instant.ofEpochSecond(response.items().getFirst().creationDate()));
    }

    private Optional<Instant> fetchLatestQuestionCommentTime(long questionId) {
        CommentsResponse response = client.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/questions/{id}/comments")
                            .queryParam("site", "stackoverflow")
                            .queryParam("sort", "creation")
                            .queryParam("order", "desc")
                            .queryParam("pagesize", 1);
                    applyAuth(builder);
                    return builder.build(questionId);
                })
                .retrieve()
                .body(CommentsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(Instant.ofEpochSecond(response.items().getFirst().creationDate()));
    }

    private Optional<Instant> fetchLatestAnswerCommentTime(long questionId) {
        List<Long> answerIds = fetchAllAnswerIds(questionId);
        if (answerIds.isEmpty()) {
            return Optional.empty();
        }

        List<Long> firstChunk = answerIds.stream().limit(100).toList();
        final String joinedIds = joinIds(firstChunk);

        CommentsResponse response = client.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/answers/{ids}/comments")
                            .queryParam("site", "stackoverflow")
                            .queryParam("sort", "creation")
                            .queryParam("order", "desc")
                            .queryParam("pagesize", 1);
                    applyAuth(builder);
                    return builder.build(joinedIds);
                })
                .retrieve()
                .body(CommentsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(Instant.ofEpochSecond(response.items().getFirst().creationDate()));
    }

    private List<ExternalUpdate> fetchAnswers(long questionId, Instant since, String questionTitle) {
        List<ExternalUpdate> result = new ArrayList<>();
        int page = 1;

        while (true) {
            final int currentPage = page;

            AnswersResponse response = client.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder
                                .path("/questions/{id}/answers")
                                .queryParam("site", "stackoverflow")
                                .queryParam("sort", "creation")
                                .queryParam("order", "asc")
                                .queryParam("pagesize", 100)
                                .queryParam("page", currentPage)
                                .queryParam("fromdate", fromDate(since))
                                .queryParam("filter", "withbody");
                        applyAuth(builder);
                        return builder.build(questionId);
                    })
                    .retrieve()
                    .body(AnswersResponse.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                break;
            }

            for (AnswerItem item : response.items()) {
                result.add(new ExternalUpdate(
                        Instant.ofEpochSecond(item.creationDate()),
                        questionTitle,
                        item.owner() == null || item.owner().displayName() == null
                                ? "unknown"
                                : item.owner().displayName(),
                        PreviewUtils.toPreview(item.body()),
                        item.link() == null ? "" : item.link(),
                        UpdateType.STACKOVERFLOW_ANSWER));
            }

            page++;
        }

        return result;
    }

    private List<ExternalUpdate> fetchQuestionComments(long questionId, Instant since, String questionTitle) {
        List<ExternalUpdate> result = new ArrayList<>();
        int page = 1;

        while (true) {
            final int currentPage = page;

            CommentsResponse response = client.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder
                                .path("/questions/{id}/comments")
                                .queryParam("site", "stackoverflow")
                                .queryParam("sort", "creation")
                                .queryParam("order", "asc")
                                .queryParam("pagesize", 100)
                                .queryParam("page", currentPage)
                                .queryParam("fromdate", fromDate(since))
                                .queryParam("filter", "withbody");
                        applyAuth(builder);
                        return builder.build(questionId);
                    })
                    .retrieve()
                    .body(CommentsResponse.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                break;
            }

            for (CommentItem item : response.items()) {
                result.add(new ExternalUpdate(
                        Instant.ofEpochSecond(item.creationDate()),
                        questionTitle,
                        item.owner() == null || item.owner().displayName() == null
                                ? "unknown"
                                : item.owner().displayName(),
                        PreviewUtils.toPreview(item.body()),
                        item.link() == null ? "" : item.link(),
                        UpdateType.STACKOVERFLOW_COMMENT));
            }

            page++;
        }

        return result;
    }

    private List<ExternalUpdate> fetchAnswerComments(long questionId, Instant since, String questionTitle) {
        List<Long> answerIds = fetchAllAnswerIds(questionId);
        if (answerIds.isEmpty()) {
            return List.of();
        }

        List<ExternalUpdate> result = new ArrayList<>();

        for (int start = 0; start < answerIds.size(); start += 100) {
            List<Long> chunk = answerIds.subList(start, Math.min(start + 100, answerIds.size()));
            final String joinedIds = joinIds(chunk);

            int page = 1;

            while (true) {
                final int currentPage = page;

                CommentsResponse response = client.get()
                        .uri(uriBuilder -> {
                            var builder = uriBuilder
                                    .path("/answers/{ids}/comments")
                                    .queryParam("site", "stackoverflow")
                                    .queryParam("sort", "creation")
                                    .queryParam("order", "asc")
                                    .queryParam("pagesize", 100)
                                    .queryParam("page", currentPage)
                                    .queryParam("fromdate", fromDate(since))
                                    .queryParam("filter", "withbody");
                            applyAuth(builder);
                            return builder.build(joinedIds);
                        })
                        .retrieve()
                        .body(CommentsResponse.class);

                if (response == null
                        || response.items() == null
                        || response.items().isEmpty()) {
                    break;
                }

                for (CommentItem item : response.items()) {
                    result.add(new ExternalUpdate(
                            Instant.ofEpochSecond(item.creationDate()),
                            questionTitle,
                            item.owner() == null || item.owner().displayName() == null
                                    ? "unknown"
                                    : item.owner().displayName(),
                            PreviewUtils.toPreview(item.body()),
                            item.link() == null ? "" : item.link(),
                            UpdateType.STACKOVERFLOW_COMMENT));
                }

                page++;
            }
        }

        return result;
    }

    private List<Long> fetchAllAnswerIds(long questionId) {
        List<Long> ids = new ArrayList<>();
        int page = 1;

        while (true) {
            final int currentPage = page;

            AnswersResponse response = client.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder
                                .path("/questions/{id}/answers")
                                .queryParam("site", "stackoverflow")
                                .queryParam("sort", "activity")
                                .queryParam("order", "desc")
                                .queryParam("pagesize", 100)
                                .queryParam("page", currentPage);
                        applyAuth(builder);
                        return builder.build(questionId);
                    })
                    .retrieve()
                    .body(AnswersResponse.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                break;
            }

            ids.addAll(response.items().stream().map(AnswerItem::answerId).toList());

            page++;
        }

        return ids;
    }

    private long fromDate(Instant since) {
        return Math.max(0, since.getEpochSecond() + 1);
    }

    private String joinIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(";"));
    }

    private void applyAuth(org.springframework.web.util.UriBuilder builder) {
        if (hasText(properties.getKey())) {
            builder.queryParam("key", properties.getKey());
        }

        if (hasText(properties.getAccessToken())) {
            builder.queryParam("access_token", properties.getAccessToken());
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record QuestionsResponse(List<QuestionItem> items) {}

    private record QuestionItem(String title) {}

    private record AnswersResponse(List<AnswerItem> items) {}

    private record AnswerItem(
            @JsonProperty("answer_id") long answerId,
            @JsonProperty("creation_date") long creationDate,
            String body,
            String link,
            Owner owner) {}

    private record CommentsResponse(List<CommentItem> items) {}

    private record CommentItem(
            @JsonProperty("creation_date") long creationDate, String body, String link, Owner owner) {}

    private record Owner(@JsonProperty("display_name") String displayName) {}
}
