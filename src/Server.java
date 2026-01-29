import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final int PORT = 8080;

    private Server(){

    }

    public static void listen() throws IOException{
        try(ServerSocket socket = new ServerSocket(PORT)){
                while (!socket.isClosed()) {
                    Socket client = socket.accept();
                    System.out.println("Accepted connection from " + client.getLocalAddress().getHostName());
                    Thread connectionHandler = new Thread(new ConnectionHandler(client));
                    connectionHandler.start();
                }
        }
    }
}
