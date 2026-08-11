import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class StatusHandler implements HttpHandler {
    private final TemperatureReader reader;
    private final TemperatureEvaluator evaluator;

    public StatusHandler(
            TemperatureReader reader,
            TemperatureEvaluator evaluator
    ) {
        this.reader = reader;
        this.evaluator = evaluator;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        double temperature = reader.read();
        SystemStatus status =
                evaluator.evaluate(temperature);
        String response = """
                {
                "temperature": %.1f,
                "status": "%s"}
                """.formatted(temperature, status);
        byte[] responseBytes =
                response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders()
                .set(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );
        exchange.sendResponseHeaders(
                200,
                responseBytes.length
        );
        try (OutputStream output =
                     exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}