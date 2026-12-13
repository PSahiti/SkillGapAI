import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class AiHandler implements HttpHandler {
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Path profile = Path.of("data", "student.json");
        String answer = "Please save your profile first.";

        if (Files.exists(profile)) {
            Student student = gson.fromJson(Files.readString(profile), Student.class);
            JsonObject careers = gson.fromJson(Files.readString(Path.of("data", "careers.json")), JsonObject.class);
            String[] required = gson.fromJson(careers.get(student.career), String[].class);
            String missing = String.join(", ", new SkillMatcher(required, student.skills).missing);

            // Which button was clicked?
            String type = String.valueOf(exchange.getRequestURI().getQuery());
            String prompt;
            String demo;

            if (type.equals("type=roadmap")) {
                prompt = "Make a short 4-week learning roadmap (beginner to advanced) with free resources and practice tasks";
                demo = "Week 1: Learn the basics\nWeek 2: Practise daily\nWeek 3: Build a mini project\nWeek 4: Revise and test yourself";
                } else if (type.equals("type=projects")) {
    prompt = "Suggest 3 beginner projects to practise the missing skills";
    demo = "1. Student record system\n2. To-do list app\n3. Portfolio website";
} else if (type.equals("type=priority")) {
    prompt = "Rank the missing skills in the order to learn them, with one reason each";
    demo = "Learn the basic skills first, then the advanced ones.";
            } 
            
            else if (type.equals("type=interview")) {
                prompt = "Give 5 interview questions with short sample answers";
                demo = "Q: Why is this skill important?\nA: Explain it with an example from your project.";
            } else {
                prompt = "Explain simply why each missing skill matters";
                demo = "These skills are commonly needed for this career.";
            }

            prompt += " for a student who wants to be a " + student.career
                    + ". Missing skills: " + missing + ". Use plain text, no markdown.";
            answer = GeminiClient.ask(prompt, demo + "\nSkills to focus on: " + missing);
        }

        byte[] bytes = gson.toJson(Map.of("text", answer)).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}