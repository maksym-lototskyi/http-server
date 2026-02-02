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
import java.util.concurrent.*;
import java.util.logging.Logger;

public class Server {
    private static final int PORT = 8080;
    private static final Logger logger = Logger.getLogger("Server Logger");

    private Server(){

    }

    public static void listen() throws IOException{
        Selector selector = Selector.open();

        try(ServerSocketChannel server = ServerSocketChannel.open(); ExecutorService service = Executors.newVirtualThreadPerTaskExecutor()) {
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
                        ConnectionContext context = (ConnectionContext) key.attachment();
                        HttpParser parser = context.parser();
                        ByteBuffer buffer = ByteBuffer.allocate(48);

                        SocketChannel channel = (SocketChannel) key.channel();
                        int n = channel.read(buffer);

                        if(n != 0) {
                            logger.info(n + " bytes read from client with address " + channel.getRemoteAddress());

                            buffer.flip();
                            parser.consume(buffer);
                            parser.tryParse().ifPresent(r -> {
                                logger.info("Successfully parsed request: " + r);
                                Future<Response> future = service.submit(() -> new RequestHandler().handle(r, new Response.ResponseBuilder(r)));
                                context.addResponse(future);
                                key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
                            });
                        }
                    }

                    if(key.isWritable()){
                        ConnectionContext context = (ConnectionContext) key.attachment();
                        context.prepareSenders();
                        if(context.hasPendingResponses()){
                            int n = context.write((SocketChannel) key.channel());
                            logger.info("Sent " + n + " bytes to client with address " + ((SocketChannel) key.channel()).getRemoteAddress());

                            if(!context.hasPendingResponses())
                                key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
                        }
                    }
                }
            }
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void handleAccept(SelectionKey key, Selector selector) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel client = serverChannel.accept();
        logger.info("Accepted connection from client with address " + client.getLocalAddress());

        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ, new ConnectionContext());
    }
}
