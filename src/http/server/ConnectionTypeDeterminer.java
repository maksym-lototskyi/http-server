package http.server;

import java.util.List;

public class ConnectionTypeDeterminer {
    public static boolean isClose(Request request){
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
}
