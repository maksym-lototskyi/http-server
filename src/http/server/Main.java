package http.server;

import http.server.Server;

import java.io.IOException;

public class Main {
    public static void main(String[] args){
        try {
            Server.listen();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
