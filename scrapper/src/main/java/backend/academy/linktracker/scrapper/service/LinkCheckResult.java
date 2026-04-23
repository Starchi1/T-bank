package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.domain.model.Link;
import backend.academy.linktracker.scrapper.external.ExternalUpdate;
import java.time.Instant;
import java.util.List;

public record LinkCheckResult(Link link, List<ExternalUpdate> updates, String error, Instant checkedAt) {}
