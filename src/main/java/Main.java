import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        TemperatureReader reader =
                new FixedTemperatureReader(72.5);
        TemperatureEvaluator evaluator =
                new TemperatureEvaluator();
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080),
                0
        );
        server.createContext(
                "/status",
                new StatusHandler(reader, evaluator)
        );
        server.start();
        System.out.println(
                "Server started: http://localhost:8080"
        );
    }
}