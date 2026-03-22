package backend.academy.linktracker.scrapper.parser;

import backend.academy.linktracker.scrapper.api.error.BadRequestException;
import java.net.URI;
import org.springframework.stereotype.Component;

@Component
public class HttpLinkParser {

    public URI parse(String rawValue) {
        try {
            URI uri = URI.create(rawValue.trim());
            String scheme = uri.getScheme();

            boolean validScheme = scheme != null
                && ("http".equalsIgnoreCase(scheme)
                || "https".equalsIgnoreCase(scheme));

            if (!validScheme || uri.getHost() == null) {
                throw new BadRequestException("Некорректная ссылка");
            }

            return uri;
        } catch (BadRequestException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BadRequestException("Некорректная ссылка");
        }
    }
}
