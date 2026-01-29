package http.server;

import http.server.parser.HttpParser;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Server {
    private static final int PORT = 8080;

    private Server(){

    }

    public static void listen() throws IOException{
        Selector selector = Selector.open();
        BlockingQueue<Request> requests = new ArrayBlockingQueue<>(500);

        try(ServerSocketChannel server = ServerSocketChannel.open()) {
            server.configureBlocking(false);
            server.bind(new InetSocketAddress(PORT));

            server.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                selector.select();

                Iterator<SelectionKey> iter = selector.selectedKeys().iterator();
                while (iter.hasNext()) {
                    SelectionKey key = iter.next();
                    iter.remove();

                    if (key.isAcceptable()) {
                        handleAccept(key, selector);
                    }

                    if (key.isReadable()) {
                        HttpParser parser = (HttpParser) key.attachment();
                        ByteBuffer buffer = ByteBuffer.allocate(48);

                        SocketChannel channel = (SocketChannel) key.channel();
                        channel.read(buffer);

                        parser.consume(buffer);
                        parser.tryParse().ifPresent(r -> {
                            try {
                                requests.put(r);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        });

                    }
                }
            }
        }
    }

    private static void handleAccept(SelectionKey key, Selector selector) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel client = serverChannel.accept();

        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ, new HttpParser());
    }
}
