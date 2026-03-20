package backend.academy.linktracker.scrapper.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.scrapper.api.error.BadRequestException;
import java.net.URI;
import org.junit.jupiter.api.Test;

class HttpLinkParserTest {

    private final HttpLinkParser parser = new HttpLinkParser();

    @Test
    void parse_shouldReturnUriForValidHttpsLink() {
        URI uri = parser.parse("https://github.com/openai/openai-java");

        assertEquals("https://github.com/openai/openai-java", uri.toString());
    }

    @Test
    void parse_shouldReturnUriForValidHttpLink() {
        URI uri = parser.parse("http://example.com/path");

        assertEquals("http://example.com/path", uri.toString());
    }

    @Test
    void parse_shouldThrowForUnsupportedScheme() {
        assertThrows(BadRequestException.class, () -> parser.parse("ftp://example.com/file"));
    }

    @Test
    void parse_shouldThrowForMissingHost() {
        assertThrows(BadRequestException.class, () -> parser.parse("https:///path-only"));
    }

    @Test
    void parse_shouldThrowForInvalidString() {
        assertThrows(BadRequestException.class, () -> parser.parse("not a link"));
    }
}
