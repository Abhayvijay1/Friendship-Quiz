
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

public class QuizServer {

    public static void main(String[] args) throws Exception {

        int port = Integer.parseInt(
            System.getenv().getOrDefault("PORT", "8080")
        );

        HttpServer server = HttpServer.create(
            new InetSocketAddress("0.0.0.0", port), 0
        );

        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) {
                path = "/index.html";
            }

            Path root = Path.of("public").toAbsolutePath().normalize();
            Path file = root.resolve(path.substring(1)).normalize();

            if (!file.startsWith(root)
                    || !Files.exists(file)
                    || Files.isDirectory(file)) {

                String msg = "404 - File Not Found";
                exchange.sendResponseHeaders(404, msg.length());

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(msg.getBytes());
                }
                return;
            }

            String type = "application/octet-stream";

            if (path.endsWith(".html")) {
                type = "text/html; charset=UTF-8";
            } else if (path.endsWith(".jpg")
                    || path.endsWith(".jpeg")) {
                type = "image/jpeg";
            } else if (path.endsWith(".png")) {
                type = "image/png";
            }

            exchange.getResponseHeaders().set("Content-Type", type);

            byte[] data = Files.readAllBytes(file);

            exchange.sendResponseHeaders(200, data.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }
        });

        server.start();

        System.out.println("Website running at http://localhost:" + port);
    }
}
