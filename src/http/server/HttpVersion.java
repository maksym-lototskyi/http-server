package http.server;

public enum HttpVersion {
    ONE("HTTP/1.0"), ONE_DOT_ONE("HTTP/1.1");

    HttpVersion(String stringRepresentation) {
        this.stringRepresentation = stringRepresentation;
    }

    private String stringRepresentation;

    public String getStringRepresentation() {
        return stringRepresentation;
    }
}
