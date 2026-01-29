package http.server;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;

public class Response {
    private final HttpVersion version;
    private final HttpStatus status;
    private final String contentType;
    private final int contentLength;
    private final String connection;
    private final byte[] body;
    private final OutputStream outputStream;
    private final PrintWriter writer;

    private Response(HttpVersion version, HttpStatus status, String contentType, int contentLength, String connection, byte[] body, OutputStream stream) {
        this.version = version;
        this.status = status;
        this.contentType = contentType;
        this.contentLength = contentLength;
        this.connection = connection;
        this.body = body;
        this.outputStream = stream;
        this.writer = new PrintWriter(outputStream);
    }

    public void send() throws IOException {
        writer.println(version.getStringRepresentation() + " " + status.toString());
        writer.println("Content-Type: " + contentType);
        writer.println("Connection: " + connection);
        writer.println("Content-Length: " + contentLength);
        writer.println();
        outputStream.write(body);
    }

    public static class ResponseBuilder{
        private final HttpVersion version;
        private HttpStatus status = HttpStatus.OK;
        private String contentType;
        private int contentLength;
        private final String connection;
        private byte[] body;
        private final OutputStream outputStream;

        public ResponseBuilder(Request request, OutputStream outputStream){
            connection = ConnectionTypeDeterminer.isClose(request) ? "close" : "keep-alive";
            this.outputStream = outputStream;
            this.version = request.getHttpVersion();
        }

        public ResponseBuilder status(HttpStatus status){
            this.status = status;
            return this;
        }

        public ResponseBuilder contentType(String contentType){
            this.contentType = contentType;
            return this;
        }

        public Response writeBody(String body){
            if(body != null) {
                this.body = body.getBytes();
                this.contentLength = body.length();
            }
            return new Response(version, status, contentType, contentLength, connection, this.body, outputStream);
        }
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getContentType() {
        return contentType;
    }

    public int getContentLength() {
        return contentLength;
    }

    public String getConnection() {
        return connection;
    }

    public byte[] getBody() {
        return body;
    }
}
