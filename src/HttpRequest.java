import java.util.List;

public interface HttpRequest {
    boolean isKeepAlive();
    List<String> contentType();
    List<String> accept();

}
