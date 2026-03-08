package backend.academy.linktracker.scrapper.store;

import java.util.List;

public record LinkMeta(List<String> tags, List<String> filters) {}
