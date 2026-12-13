import com.google.gson.Gson;
import org.apache.pdfbox.Loader;

public class SetupCheck {
    public static void main(String[] args) {
        System.out.println("Java: " + System.getProperty("java.version"));
        System.out.println("Gson: " + new Gson().toJson(new String[]{"Java", "OOP"}));
        System.out.println("PDFBox: " + Loader.class.getSimpleName() + " found");

        String key = System.getenv("GEMINI_API_KEY");
        System.out.println("API key: " + (key == null ? "NOT set" : "set"));
    }
}