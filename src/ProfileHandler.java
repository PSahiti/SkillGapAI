import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ProfileHandler implements HttpHandler {
    private final Gson gson = new Gson();
    private final Path file = Path.of("data", "student.json");

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String reply;

        if (exchange.getRequestMethod().equals("POST")) {
            // 1. Read what the browser sent
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            // 2. Turn the JSON text into a Student object
            Student student = gson.fromJson(body, Student.class);

            // 3. Save it in a file
            Files.writeString(file, gson.toJson(student));
            reply = "{\"message\":\"Profile saved!\"}";
        } else {
            // Send back the saved profile, or an empty one
            reply = Files.exists(file) ? Files.readString(file) : "{}";
        }

        byte[] bytes = reply.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}