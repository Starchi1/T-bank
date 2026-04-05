package backend.academy.linktracker.scrapper.util;

public final class PreviewUtils {

    private static final int PREVIEW_LIMIT = 200;

    private PreviewUtils() {}

    public static String toPreview(String value) {
        if (value == null || value.isBlank()) {
            return "Описание отсутствует";
        }

        String cleaned = stripHtml(value)
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replaceAll("\\s+", " ")
                .trim();

        if (cleaned.isBlank()) {
            return "Описание отсутствует";
        }

        if (cleaned.length() <= PREVIEW_LIMIT) {
            return cleaned;
        }

        return cleaned.substring(0, PREVIEW_LIMIT) + "...";
    }

    private static String stripHtml(String value) {
        return value.replaceAll("<[^>]+>", " ");
    }
}
