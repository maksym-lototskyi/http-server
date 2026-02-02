package http.server;

import http.server.parser.HttpParser;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public final class ConnectionContext {
    private final HttpParser parser;

    private final Queue<Future<Response>> pendingResponses = new ArrayDeque<>();

    private final Queue<ResponseSender> sendQueue = new ArrayDeque<>();

    private ResponseSender currentSender;

    public ConnectionContext() {
        this.parser = new HttpParser();
    }

    public HttpParser parser() {
        return parser;
    }

    public void addResponse(Future<Response> future) {
        pendingResponses.add(future);
    }

    public void prepareSenders() throws ExecutionException, InterruptedException {
        while (!pendingResponses.isEmpty()) {
            Future<Response> f = pendingResponses.peek();
            if (!f.isDone()) break;

            pendingResponses.poll();
            Response response = f.get();
            sendQueue.add(new ResponseSender(response));
        }
    }

    public boolean hasPendingResponses() {
        return currentSender != null || !sendQueue.isEmpty() || !pendingResponses.isEmpty();
    }

    public int write(SocketChannel channel) throws IOException {
        if (currentSender == null) {
            currentSender = sendQueue.poll();
            if (currentSender == null) return 0;
        }

        int n = currentSender.writeTo(channel);

        if (currentSender.isDone()) {
            currentSender = null;
        }
        return n;
    }
}

