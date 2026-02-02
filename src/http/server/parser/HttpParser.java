package http.server.parser;

import http.server.HttpVersion;
import http.server.InvalidRequestException;
import http.server.Request;
import http.server.ResizableByteBuffer;

import java.nio.ByteBuffer;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class HttpParser {
    private final Logger logger = Logger.getLogger("HttpParser");
    private final ResizableByteBuffer input = new ResizableByteBuffer();
    private ParsingState state = ParsingState.REQUEST_LINE;
    private Request.RequestBuilder builder;
    private int bodyBytesRemaining;

    private static final Pattern HEADER_NAME = Pattern.compile("^[!#$%&'*+\\-.^_`|~0-9A-Za-z]+$");
    private static final Pattern HEADER_VALUE = Pattern.compile("^[\\x09\\x20-\\x7E\\x80-\\xFF]*$");

    public Optional<Request> tryParse() {
        logger.info("Attempting to parse request " + input.size());
        while (true) {
            switch (state) {

                case REQUEST_LINE -> {
                    String line = input.readLine();
                    if (line == null) return Optional.empty();

                    builder = parseRequestLine(line);
                    logger.info("Parsed request line: " + line);
                    state = ParsingState.HEADERS;
                }

                case HEADERS -> {
                    Map<String, List<String>> headers = new HashMap<>();

                    while (true) {
                        String line = input.readLine();
                        if (line == null) return Optional.empty();

                        if (line.isEmpty()) {
                            builder.headers(headers);

                            int cl = parseContentLength(headers);
                            if (cl > 0) {
                                bodyBytesRemaining = cl;
                                state = ParsingState.BODY;
                            } else {
                                return finishRequest();
                            }
                            break;
                        }

                        parseHeaderLine(line, headers);
                    }
                    logger.info("Parsed headers: " + headers);
                }

                case BODY -> {
                    if (input.size() < bodyBytesRemaining) {
                        return Optional.empty();
                    }

                    byte[] body = input.readBytes(bodyBytesRemaining);
                    builder.body(body);
                    logger.info("Parsed body " + new String(body == null ? new byte[0] : body));
                    return finishRequest();
                }
            }
        }
    }

    public void consume(ByteBuffer buffer) {
        while (buffer.hasRemaining()) {
            input.push(buffer.get());
        }
    }

    private void parseHeaderLine(String line, Map<String, List<String>> headers) {
        int columnIndex = line.indexOf(":");
        if (columnIndex <= 0)
            throw new InvalidRequestException("Header must contain a \":\" delimiter, and must not start with it");

        if (line.startsWith(" ") || line.startsWith("\t"))
            throw new InvalidRequestException("Header must start with a non-whitespace character");

        String name = line.substring(0, columnIndex);
        String value = line.substring(columnIndex + 1);

        if (!HEADER_NAME.matcher(name).matches())
            throw new InvalidRequestException("Invalid format for header name");

        value = value.strip();
        if (!HEADER_VALUE.matcher(value).matches())
            throw new InvalidRequestException("Invalid format for header value");

        headers.computeIfAbsent(name.toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(value);
    }

    private String[] validateRequestLine(String requestLine) {
        String[] parts = requestLine.split(" ");
        if (parts.length != 3) throw new InvalidRequestException("Invalid request line");

        return parts;
    }

    private Request.RequestBuilder parseRequestLine(String requestLine) {
        String[] parts = validateRequestLine(requestLine);

        String path = parts[1];
        String method = parts[0];
        String version = parts[2];

        HttpVersion httpVersion = switch (version) {
            case "HTTP/1.0" -> HttpVersion.ONE;
            case "HTTP/1.1" -> HttpVersion.ONE_DOT_ONE;
            default -> throw new InvalidRequestException("Unsupported HTTP method " + version);
        };

        return new Request.RequestBuilder(method, path, httpVersion);
    }

    private int parseContentLength(Map<String, List<String>> headers) {
        if(headers.containsKey("content-length")){
            try {
                int contentLength = Integer.parseInt(headers.get("content-length").getLast());
                if(contentLength < 0) throw new InvalidRequestException("Content length can not be less then zero");
            }
            catch (NumberFormatException e){
                throw new InvalidRequestException("Invalid value for content length", e);
            }
        }
        return 0;
    }

    private Optional<Request> finishRequest() {
        Request req = builder.build();
        builder = null;
        bodyBytesRemaining = 0;
        state = ParsingState.REQUEST_LINE;
        return Optional.of(req);
    }
}
