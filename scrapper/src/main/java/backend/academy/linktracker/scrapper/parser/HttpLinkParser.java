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

            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new BadRequestException("Некорректная ссылка");
            }

            if (uri.getHost() == null) {
                throw new BadRequestException("Некорректная ссылка");
            }

            return uri;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("Некорректная ссылка");
        }
    }
}
