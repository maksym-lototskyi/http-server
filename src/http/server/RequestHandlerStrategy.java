package http.server;

public interface RequestHandlerStrategy {
    Response handle(Request request);
}
