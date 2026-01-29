package http.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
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

                WORKERS.submit(() -> new RequestHandler().handle(request, new Response.ResponseBuilder(request, out)));

                if (shouldClose(request)) break;
            }
        } catch (IOException e) {

        } finally {
            try {
                if(!isClosed())
                    close();
            } catch (IOException e) {
            }
        }
    }

    private boolean shouldClose(Request request) {
       return ConnectionTypeDeterminer.isClose(request);
    }

    public boolean isClosed(){
        return client.isClosed();
    }

    public void close() throws IOException {
        client.close();
    }
}
