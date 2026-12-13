import com.google.gson.Gson;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class GeminiClient {
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    static String ask(String prompt, String demoAnswer) {
        try {
            String key = System.getenv("GEMINI_API_KEY");
            if (key == null) throw new Exception("No API key");

            // 1. Put the question into JSON
            String body = new Gson().toJson(Map.of("contents",
                    List.of(Map.of("parts", List.of(Map.of("text", prompt))))));

            // 2. Send it to Gemini
            HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", key)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new Exception("API error " + response.statusCode());

            // 3. Pick the answer text out of the reply
            return JsonParser.parseString(response.body()).getAsJsonObject()
                    .getAsJsonArray("candidates").get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts").get(0).getAsJsonObject()
                    .get("text").getAsString();
        } catch (Exception e) {
            System.out.println("AI unavailable: " + e.getMessage());
            return "DEMO MODE (sample answer)\n\n" + demoAnswer;
        }
    }
}