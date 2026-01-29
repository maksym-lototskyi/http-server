package http.server;

import java.util.*;

public class Request {
    private final String path;
    private final String method;
    private final HttpVersion httpVersion;
    private final Map<String, List<String>> headers;
    private final byte[] body;

    private Request(String method, String path, HttpVersion httpVersion, Map<String, List<String>> headers, byte[] body){
        if(!method.matches("^[!#$%&'*+\\-.^_`|~0-9A-Za-z]+$"))
            throw new IllegalArgumentException("HTTP method contains invalid characters");
        if(path == null)
            throw new IllegalArgumentException("Path cannot be null");
        if(httpVersion == null) throw new IllegalArgumentException("HTTP version must not be null");

        this.httpVersion = httpVersion;
        this.path = path;
        this.method = method.toUpperCase(Locale.ROOT);
        this.headers = Map.copyOf(headers);
        this.body = body;
    }

    public static class RequestBuilder{
        private final String path;
        private final String method;
        private final HttpVersion version;
        private Map<String, List<String>> headers;
        private byte[] body;

        public RequestBuilder(String method, String path, HttpVersion version) {
            this.path = path;
            this.version = version;
            this.method = method;
        }

        public RequestBuilder headers(Map<String, List<String>> headers){
            if(headers == null) this.headers = Map.of();
            else{
                Map<String, List<String>> headersCopy = new HashMap<>();
                for(Map.Entry<String, List<String>> e : headers.entrySet()){
                    headersCopy.put(e.getKey().toLowerCase(Locale.ROOT), List.copyOf(e.getValue()));
                }
                this.headers = headersCopy;
            }
            return this;
        }

        public RequestBuilder body(byte[] body) {
            this.body = body == null ? null : body.clone();
            return this;
        }

        public Request build(){
            if(headers == null) headers = Map.of();
            return new Request(method, path, version, headers, body);
        }
    }

    public HttpVersion getHttpVersion(){
        return httpVersion;
    }
    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }

    public Map<String, List<String>> getHeaders() {
        return Map.copyOf(headers);
    }

    public boolean hasBody() {
        return body != null;
    }

    public byte[] getBody() {
        return body == null ? new byte[0] : body.clone();
    }


    @Override
    public String toString() {
        return "http.server.Request{" +
                "path='" + path + '\'' +
                ", method=" + method +
                ", headers=" + headers +
                ", body='" + body + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Request request = (Request) o;
        return Objects.equals(path, request.path) && Objects.equals(method, request.method) && Objects.equals(headers, request.headers) && Arrays.equals(body, request.body);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(path, method, headers);
        result = 31 * result + Arrays.hashCode(body);
        return result;
    }
}
