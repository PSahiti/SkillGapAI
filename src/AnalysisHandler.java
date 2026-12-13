import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class AnalysisHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Path profile = Path.of("data", "student.json");
        String reply = "{\"error\":\"Please save your profile first\"}";

        if (Files.exists(profile)) {
            // 1. Load your profile
            Student student = gson.fromJson(Files.readString(profile), Student.class);

            // 2. Load the skills needed for your career
            String text = Files.readString(Path.of("data", "careers.json"));
            JsonObject careers = gson.fromJson(text, JsonObject.class);
            String[] required = gson.fromJson(careers.get(student.career), String[].class);

            // 3. Compare them
            reply = gson.toJson(new SkillMatcher(required, student.skills));
        }

        byte[] bytes = reply.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}