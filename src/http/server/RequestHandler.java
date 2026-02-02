package http.server;

import java.io.IOException;

public class RequestHandler {
    private static final String ORIGIN = "C:/Users/maks9/";
    public Response handle(Request request, Response.ResponseBuilder responseBuilder){
        return switch (request.getMethod()){
            case "GET" -> responseBuilder.status(HttpStatus.OK)
                        .contentType("text/plain")
                        .writeBody("Hello world");
            default -> throw new IllegalStateException("Unexpected value: " + request.getMethod());
        };
    }

    private void doGet(Request request, Response.ResponseBuilder builder) throws IOException {

    }
}
