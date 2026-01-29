import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.*;

public class ConnectionHandler implements Runnable{
    private final Socket client;
    private static final ExecutorService WORKERS = Executors.newCachedThreadPool();
    public ConnectionHandler(Socket client){
        this.client = client;
    }

    @Override
    public void run() {
        try (InputStream in = client.getInputStream(); OutputStream out = client.getOutputStream()) {
            HttpParser parser = new HttpParser(in);

            while (true) {
                Request request = parser.parseRequest();
                if (request == null) break;

                Future<Response> future =
                        WORKERS.submit(new RequestHandler(request));

                Response res = future.get();

                writeResponse(out, res);

                if (shouldClose(request)) break;
            }
        } catch (IOException | InterruptedException | ExecutionException e) {

        } finally {
            try {
                if(!isClosed())
                    close();
            } catch (IOException e) {
            }
        }
    }

    private void writeResponse(OutputStream out, Response response) throws IOException {
        out.write((response.requestLine() + "\r\nContent-Length: 9\r\nContent-type: text/plain\r\n\r\n" + "Some data").getBytes());
    }

    private boolean shouldClose(Request request) {
        HttpVersion version = request.getHttpVersion();
        List<String> connectionModes = request.getHeaders().get("connection");

        return switch (version){
            case ONE -> {
                if(connectionModes == null) yield true;
                if(connectionModes.size() == 1) yield !connectionModes.getFirst().equalsIgnoreCase("keep-alive");
                yield true;
            }
            case ONE_DOT_ONE -> {
                if(connectionModes == null) yield false;
                if(connectionModes.size() == 1) yield connectionModes.getFirst().equalsIgnoreCase("close");
                yield false;
            }
        };
    }

    public boolean isClosed(){
        return client.isClosed();
    }

    public void close() throws IOException {
        client.close();
    }
}
