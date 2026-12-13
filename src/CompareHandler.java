import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class CompareHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Path profile = Path.of("data", "student.json");
        Map<String, SkillMatcher> results = new LinkedHashMap<>();

        if (Files.exists(profile)) {
            Student student = gson.fromJson(Files.readString(profile), Student.class);
            JsonObject careers = gson.fromJson(Files.readString(Path.of("data", "careers.json")), JsonObject.class);

            // Check your skills against each career, one by one
            for (String career : careers.keySet()) {
                String[] required = gson.fromJson(careers.get(career), String[].class);
                results.put(career, new SkillMatcher(required, student.skills));
            }
        }

        byte[] bytes = gson.toJson(results).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}