import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class StaticFileHandler implements HttpHandler {
    private final Path webFolder = Path.of("web").toAbsolutePath().normalize();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Which page did the browser ask for?
        String address = exchange.getRequestURI().getPath();
        if (address.equals("/")) {
            address = "/index.html";
        }

        Path file = webFolder.resolve(address.substring(1)).normalize();

        // Only allow files that exist inside the web folder
        if (!file.startsWith(webFolder) || !Files.isRegularFile(file)) {
            send(exchange, 404, "text/plain", "Page not found".getBytes());
            return;
        }

        send(exchange, 200, getType(file.toString()), Files.readAllBytes(file));
    }

    // Tells the browser what kind of file it is receiving
    private String getType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "text/javascript; charset=utf-8";
        return "application/octet-stream";
    }

    private void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}