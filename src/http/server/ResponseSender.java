package http.server;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public final class ResponseSender {

    private final ByteBuffer headerBuffer;
    private final ByteBuffer bodyBuffer;

    public ResponseSender(Response response) {
        this.headerBuffer = encodeHeaders(response);
        this.bodyBuffer = ByteBuffer.wrap(response.getBody());
    }

    public int writeTo(SocketChannel channel) throws IOException {
        if (headerBuffer.hasRemaining()) {
            return channel.write(headerBuffer);
        }

        if (bodyBuffer.hasRemaining()) {
            return channel.write(bodyBuffer);
        }
        return 0;
    }

    public boolean isDone() {
        return !headerBuffer.hasRemaining() && !bodyBuffer.hasRemaining();
    }

    private ByteBuffer encodeHeaders(Response response){
        StringBuilder builder = new StringBuilder();
        String contentType = response.getContentType();
        int contentLength = response.getContentLength();
        String connection = response.getConnection();
        HttpVersion httpVersion = response.getVersion();
        HttpStatus status = response.getStatus();

        builder.append(httpVersion.getStringRepresentation()).append(" ").append(status.toString()).append('\r').append('\n')
                .append("Content-Type: ").append(contentType).append('\r').append('\n')
                .append("Content-Length: ").append(contentLength).append('\r').append('\n')
                .append("Connection: ").append(connection).append('\r').append('\n')
                .append('\r').append('\n');

        return ByteBuffer.wrap(builder.toString().getBytes());
    }
}

