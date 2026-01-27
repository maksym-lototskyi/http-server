import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpParserTest {
    static InputStream http(String s) {
        return new BufferedInputStream(
                new ByteArrayInputStream(
                        s.getBytes(StandardCharsets.US_ASCII)
                )
        );
    }


    @Test
    void testThatValidRequestIsParsedCorrectly() throws IOException {
        String raw =
                "POST /test HTTP/1.1\r\n" +
                        "Host: example.com\r\n" +
                        "Content-Length: 5\r\n" +
                        "\r\n" +
                        "hello";

        Request expected = new Request.RequestBuilder("POST", "/test")
                .headers(Map.of(
                        "host", List.of("example.com"),
                        "content-length", List.of("5")
                ))
                .body("hello".getBytes())
                .build();

        HttpParser parser = new HttpParser(http(raw));

        Request request = parser.parseRequest();

        assertEquals(expected, request);
    }

    @Test
    void testThatNoContentLengthProducesNullBody() throws IOException {
        String raw =
                "POST /test HTTP/1.1\r\n" +
                        "Host: example.com\r\n" +
                        "\r\n" +
                        "hello";

        Request expected = new Request.RequestBuilder("POST", "/test")
                .headers(Map.of(
                        "host", List.of("example.com")
                ))
                .body(null)
                .build();

        HttpParser parser = new HttpParser(http(raw));
        Request request = parser.parseRequest();

        assertEquals(expected, request);
        assertEquals(Optional.empty(), request.getBody());
    }
}