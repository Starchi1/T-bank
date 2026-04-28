package backend.academy.linktracker.bot.util;

import java.net.URI;
import org.springframework.stereotype.Component;

@Component
public class HttpUrlValidator {

    public boolean isValid(String value) {
        try {
            URI uri = URI.create(value.trim());
            String scheme = uri.getScheme();

            return scheme != null
                    && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }
}
