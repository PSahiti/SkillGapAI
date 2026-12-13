import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/profile", new ProfileHandler());
        server.createContext("/api/analyze", new AnalysisHandler());
        server.createContext("/api/ai", new AiHandler());
        server.createContext("/api/resume", new ResumeHandler());
        server.createContext("/api/compare", new CompareHandler());
        server.start();
        System.out.println("Server running at http://localhost:8080");
    }
}