import java.util.concurrent.Callable;

public class RequestHandler implements Callable<Response> {
    private final Request request;

    public RequestHandler(Request request) {
        this.request = request;
    }

    @Override
    public Response call() throws Exception {
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Response response = new Response("HTTP/1.1 200 OK");
        return response;
    }
}
