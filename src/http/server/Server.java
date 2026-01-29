package http.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class Server {
    private static final int PORT = 8080;

    private Server(){

    }

    public static void listen() throws IOException{
        Selector selector = Selector.open();


        try(ServerSocket socket = new ServerSocket(PORT)){
                while (!socket.isClosed()) {
                    Socket client = socket.accept();

                    SocketChannel channel = client.getChannel();
                    channel.configureBlocking(false);

                    channel.register(selector, SelectionKey.OP_READ);

                    while(true){
                        int readyChannels = selector.select();
                        if(readyChannels == 0) continue;

                        Set<SelectionKey> keys = selector.selectedKeys();
                        Iterator<SelectionKey> keyIterator = keys.iterator();

                        while(keyIterator.hasNext()){
                            SelectionKey key = keyIterator.next();

                            if(key.isReadable()){

                            }
                        }
                    }
                }
        }
    }
}
