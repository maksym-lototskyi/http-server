import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Pattern;

public class HttpParser implements AutoCloseable{
    private final InputStream stream;
    private final byte[] buffer = new byte[512];
    private int currPos = 0;
    private int limit = 0;
    private static final Pattern HEADER_NAME = Pattern.compile("^[!#$%&'*+\\-.^_`|~0-9A-Za-z]+$");
    private static final Pattern HEADER_VALUE = Pattern.compile("^[\\x09\\x20-\\x7E\\x80-\\xFF]*$");

    public HttpParser(InputStream stream) {
        this.stream = stream;
    }

    public Request parseRequest() throws IOException {
        String requestLine = readLine();
        if(requestLine == null) return null;

        String[] parts = validateRequestLine(requestLine);

        String path = parts[1];
        String method = parts[0];
        String version = parts[2];

        HttpVersion httpVersion = switch (version){
            case "HTTP/1.0" -> HttpVersion.ONE;
            case "HTTP/1.1" -> HttpVersion.ONE_DOT_ONE;
            default -> throw new InvalidRequestException("Unsupported HTTP method " + version);
        };

        Map<String, List<String>> headers = parseHeaders();
        List<String> contentLengthList = headers.get("content-length");
        String contentLength = contentLengthList == null ? null : contentLengthList.getLast();

        Request.RequestBuilder builder = new Request.RequestBuilder(method, path, httpVersion)
                .headers(headers);

        if(!method.equalsIgnoreCase("get") && contentLength != null)
            builder.body(getBody(contentLength));

        Request request = builder.build();
        System.out.println(request);
        return request;
    }

    private byte[] getBody(String contentLength) throws IOException {
        try(ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            int n = Integer.parseInt(contentLength);
            if(n < 0) throw new InvalidRequestException("Content length can not be less than 0");

            while(n > 0){
                int toRead = Math.min(limit - currPos, n);
                if(currPos >= limit){
                    currPos = 0;
                    limit = stream.read(buffer);

                    if(limit == -1) break;
                }
                outputStream.write(buffer, currPos, toRead);
                n-= toRead;
            }

            if(n != 0) throw new InvalidRequestException("The content length does not match the actual body size");
            return outputStream.toByteArray();
        }
        catch (NumberFormatException e){
            throw new InvalidRequestException("Content length is not valid", e);
        }
    }

    private String[] validateRequestLine(String requestLine){
        String[] parts = requestLine.split(" ");
        if(parts.length != 3) throw new InvalidRequestException("Invalid request line");

        return parts;
    }

    private Map<String, List<String>> parseHeaders() throws IOException {
        Map<String, List<String>> headers = new HashMap<>();
        String line;
        while((line = readLine()) != null){
            if(line.isEmpty()) break;

            int columnIndex = line.indexOf(":");
            if(columnIndex <= 0) throw new InvalidRequestException("Header must contain a \":\" delimiter, and must not start with it");

            if(line.startsWith(" ") || line.startsWith("\t")) throw new InvalidRequestException("Header must start with a non-whitespace character");

            String name = line.substring(0, columnIndex);
            String value = line.substring(columnIndex + 1);

            if(!HEADER_NAME.matcher(name).matches()) throw new InvalidRequestException("Invalid format for header name");

            value = value.strip();
            if(!HEADER_VALUE.matcher(value).matches()) throw new InvalidRequestException("Invalid format for header value");

            headers.computeIfAbsent(name.toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(value);
        }

        return headers;
    }

    private String readLine() throws IOException {
        StringBuilder line = new StringBuilder();

        while(true){
            if(currPos >= limit){
                currPos = 0;
                limit = stream.read(buffer);

                if(limit == -1) return line.isEmpty() ? null : line.toString();
            }
            char c = (char) buffer[currPos++];

            if(c == '\n') break;
            if(c != '\r') line.append(c);
        }
        return line.toString();
    }


    @Override
    public void close() throws IOException {
        stream.close();
    }
}
