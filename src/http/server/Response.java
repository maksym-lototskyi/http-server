package http.server;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.channels.SocketChannel;
import java.util.Arrays;

public class Response {
    private final HttpVersion version;
    private final HttpStatus status;
    private final String contentType;
    private final String connection;
    private final byte[] body;

    private Response(HttpVersion version, HttpStatus status, String contentType, String connection, byte[] body) {
        this.version = version;
        this.status = status;
        this.contentType = contentType;
        this.connection = connection;
        this.body = body;
    }

    public static class ResponseBuilder{
        private final HttpVersion version;
        private HttpStatus status = HttpStatus.OK;
        private String contentType;
        private final String connection;
        private byte[] body;

        public ResponseBuilder(Request request){
            connection = ConnectionTypeDeterminer.isClose(request) ? "close" : "keep-alive";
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
            return writeBody(body == null ? null : body.getBytes());
        }

        public Response writeBody(byte[] body){
            if(body != null){
                this.body = body.clone();
            }
            else{
                this.body = new byte[0];
            }
            return new Response(version, status, contentType, connection, this.body);
        }

        public Response build(){
            if(body == null) body = new byte[0];
            return new Response(version, status, contentType, connection, this.body);
        }
    }

    public HttpVersion getVersion() {
        return version;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getContentType() {
        return contentType;
    }

    public int getContentLength() {
        return body.length;
    }

    public String getConnection() {
        return connection;
    }

    public byte[] getBody() {
        return body.clone();
    }
}
