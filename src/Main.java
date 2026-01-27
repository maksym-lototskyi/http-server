import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException, IOException {
        try (HttpParser parser = new HttpParser(new FileInputStream("test.txt"))){
            System.out.println(parser.parseRequest());
        }
        BlockingQueue<DummyRequest> requests = new ArrayBlockingQueue<>(100);
        Thread handler = new Thread(() -> handleRequests(requests));
        handler.start();
        for (int i = 0; i < 4; i++) {
            requests.put(new DummyRequest(String.format("/path/%d", i)));
        }
        Thread.sleep(Duration.of(5, ChronoUnit.SECONDS));
        System.out.println("5 seconds passed, killing server");
        handler.interrupt();
    }

    private static void handleRequests(BlockingQueue<DummyRequest> requests) {
        try (ExecutorService service = Executors.newCachedThreadPool()){
            while(true){
                DummyRequest request = requests.take();
                service.submit(() -> handleRequest(request));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void handleRequest(DummyRequest request){
        System.out.println("Handling request for " + request.path());
        try {
            Thread.sleep(Duration.of(2, ChronoUnit.SECONDS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Done with reqeust for " + request.path());
    }
}

record DummyRequest(String path){

}
