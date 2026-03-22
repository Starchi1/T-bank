package backend.academy.linktracker.scrapper.domain.model;

public record SubscriptionView(
    long subscriptionId,
    long linkId,
    String url
) {
}
