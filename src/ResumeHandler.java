import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class ResumeHandler implements HttpHandler {
    private final String[] known = {"Java", "OOP", "Collections", "DSA", "SQL", "Git", "HTML", "CSS",
            "JavaScript", "Python", "Excel", "Statistics", "Data Visualization", "Networking",
            "Linux", "Cryptography", "Web Security"};

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String skills = "";
        String message;

        // 1. Read the uploaded PDF
        try (PDDocument pdf = Loader.loadPDF(exchange.getRequestBody().readAllBytes())) {
            String text = new PDFTextStripper().getText(pdf);

            // 2. Remove email and phone number before using AI
            text = text.replaceAll("\\S+@\\S+", "").replaceAll("\\+?\\d[\\d -]{8,}\\d", "");

            // 3. Ask AI for the skills
            String answer = GeminiClient.ask("List only the technical skills in this resume, separated by commas. "
                    + "Where they match, use these names: " + String.join(", ", known) + "\n\n" + text, "");

            if (answer.startsWith("DEMO MODE")) {
                skills = findSkills(text);
                message = "Demo mode: skills found by keyword search. Please check them.";
            } else {
                skills = answer.trim();
                message = "AI found these skills. Edit them if needed, then save.";
            }
        } catch (IOException e) {
            message = "Could not read this PDF.";
        }

        byte[] bytes = new Gson().toJson(Map.of("skills", skills, "message", message))
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    // Backup method: look for known skill words
    private String findSkills(String text) {
        List<String> found = new ArrayList<>();
        for (String skill : known) {
            String pattern = "(?i)(?<![a-z])" + Pattern.quote(skill) + "(?![a-z])";
            if (Pattern.compile(pattern).matcher(text).find()) {
                found.add(skill);
            }
        }
        return String.join(", ", found);
    }
}