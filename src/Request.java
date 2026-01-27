import java.util.*;

public class Request {
    private final String path;
    private final String method;
    private Map<String, List<String>> headers;
    private byte[] body;

    private Request(String method, String path){
        if(!method.matches("^[!#$%&'*+\\-.^_`|~0-9A-Za-z]+$"))
            throw new IllegalArgumentException("HTTP method contains invalid characters");
        if(path == null)
            throw new IllegalArgumentException("Path cannot be null");

        this.path = path;
        this.method = method.toUpperCase(Locale.ROOT);
    }

    public static class RequestBuilder{
        private final Request request;

        public RequestBuilder(String method, String path) {
            this.request = new Request(method, path);
        }

        public RequestBuilder headers(Map<String, List<String>> headers){
            if(headers == null) request.headers = Map.of();
            else{
                Map<String, List<String>> headersCopy = new HashMap<>();
                for(Map.Entry<String, List<String>> e : headers.entrySet()){
                    headersCopy.put(e.getKey(), List.copyOf(e.getValue()));
                }
                request.headers = headersCopy;
            }
            return this;
        }

        public RequestBuilder body(byte[] body) {
            request.body = body == null ? null : body.clone();
            return this;
        }

        public Request build(){
            if(request.headers == null) request.headers = Map.of();
            return request;
        }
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

    public Optional<byte[]> getBody() {
        return body == null ? Optional.empty() : Optional.of(Arrays.copyOf(body, body.length));
    }

    @Override
    public String toString() {
        return "Request{" +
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
