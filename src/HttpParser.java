import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class HttpParser implements AutoCloseable{
    private final InputStream stream;
    private final byte[] buffer = new byte[512];
    private int currPos = 0;
    private int limit = 0;

    public HttpParser(InputStream stream) {
        this.stream = stream;
    }

    public Request parseRequest() throws IOException {
        String requestLine = readLine();
        String[] parts = validateRequestLine(requestLine);

        String path = parts[1];
        String method = parts[0];

        Map<String, List<String>> headers = parseHeaders();
        List<String> contentLengthList = headers.get("content-length");
        String contentLength = contentLengthList == null ? null : contentLengthList.getLast();

        Request.RequestBuilder builder = new Request.RequestBuilder(method, path)
                .headers(headers);

        if(!method.equalsIgnoreCase("get") && contentLength != null)
            builder.body(getBody(contentLength));

        return builder.build();
    }

    private byte[] getBody(String contentLength) throws IOException {
        try(ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            int n = Integer.parseInt(contentLength);
            if(n < 0) throw new InvalidRequestException("Content length can not be less than 0");

            while(n > 0){
                if(currPos >= limit){
                    currPos = 0;
                    limit = stream.read(buffer);

                    if(limit == -1) break;
                }
                outputStream.write(buffer[currPos++]);
                n--;
            }

            return outputStream.size() == 0 ? null : outputStream.toByteArray();
        }
        catch (NumberFormatException e){
            throw new InvalidRequestException("Content length is not valid", e);
        }
    }

    private String[] validateRequestLine(String requestLine){
        if(requestLine == null) throw new IllegalArgumentException("Invalid request header");

        String[] parts = requestLine.split(" ");
        if(parts.length != 3) throw new IllegalArgumentException("Invalid request header");

        return parts;
    }

    private Map<String, List<String>> parseHeaders() throws IOException {
        Map<String, List<String>> headers = new HashMap<>();
        String line;
        while((line = readLine()) != null){
            if(line.isBlank()) break;
            String[] headerParts = line.split(": ");
            headers.computeIfAbsent(headerParts[0].toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(headerParts[1]);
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
