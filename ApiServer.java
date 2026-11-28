import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class ApiServer {

    public static void main(String[] args) throws Exception {

        int port = Integer.parseInt(
            System.getenv().getOrDefault("PORT", "8080")
        );

        HttpServer server = HttpServer.create(
            new InetSocketAddress(port), 0
        );

        server.createContext("/api/test", exchange -> {

            String response = "Java Backend Connected Successfully!";
            exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin", "*"
            );

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);

            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.createContext("/api/register", exchange -> {

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Origin", "*"
    );

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Headers", "Content-Type"
    );

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Methods", "POST, OPTIONS"
    );

    if (exchange.getRequestMethod().equals("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
    }

    String body = new String(
        exchange.getRequestBody().readAllBytes(),
        StandardCharsets.UTF_8
    );

    Map<String, String> data = new HashMap<>();

    for (String pair : body.split("&")) {
        String[] parts = pair.split("=", 2);

        if (parts.length == 2) {
            data.put(
                URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
            );
        }
    }

    boolean success = AuthDAO.register(
        data.get("name"),
        data.get("email"),
        data.get("password")
    );

    String response = success
        ? "Registration successful!"
        : "Registration failed. Check your details or email.";

    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

    exchange.sendResponseHeaders(success ? 200 : 400, bytes.length);

    try (OutputStream os = exchange.getResponseBody()) {
        os.write(bytes);
    }
});
       server.createContext("/api/login", exchange -> {

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Origin", "*"
    );

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Headers", "Content-Type"
    );

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Methods", "POST, OPTIONS"
    );

    if (exchange.getRequestMethod().equals("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
    }

    String body = new String(
        exchange.getRequestBody().readAllBytes(),
        StandardCharsets.UTF_8
    );

    Map<String, String> data = new HashMap<>();

    for (String pair : body.split("&")) {
        String[] parts = pair.split("=", 2);

        if (parts.length == 2) {
            data.put(
                URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
            );
        }
    }

    boolean success = AuthDAO.login(
        data.get("email"),
        data.get("password")
    );

    String response = success
        ? "Login successful!"
        : "Invalid email or password!";

    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

    exchange.sendResponseHeaders(success ? 200 : 401, bytes.length);

    try (OutputStream os = exchange.getResponseBody()) {
        os.write(bytes);
    }
});
        server.createContext("/api/jobs", exchange -> {

            exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().add(
                "Access-Control-Allow-Methods", "GET, POST, OPTIONS"
            );

            exchange.getResponseHeaders().add(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (exchange.getRequestMethod().equals("GET")) {

                List<Map<String, Object>> jobs = JobDAO.getAllJobs();

                StringBuilder json = new StringBuilder("[");
                
                for (int i = 0; i < jobs.size(); i++) {
                    Map<String, Object> job = jobs.get(i);

                    if (i > 0) {
                        json.append(",");
                    }

                    json.append("{");
                    json.append("\"id\":").append(job.get("id")).append(",");
                    json.append("\"company\":\"").append(escape(job.get("company"))).append("\",");
                    json.append("\"role\":\"").append(escape(job.get("role"))).append("\",");
                    json.append("\"status\":\"").append(escape(job.get("status"))).append("\",");
                    json.append("\"date\":\"").append(escape(job.get("date"))).append("\",");
                    json.append("\"deadline\":\"").append(escape(job.get("deadline"))).append("\",");
                    json.append("\"interview\":\"").append(escape(job.get("interview"))).append("\",");
                    json.append("\"result\":\"").append(escape(job.get("result"))).append("\"");
                    json.append("}");
                }

                json.append("]");

                byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().add(
                    "Content-Type", "application/json"
                );

                exchange.sendResponseHeaders(200, bytes.length);

                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();

            } else if (exchange.getRequestMethod().equals("POST")) {

                InputStream input = exchange.getRequestBody();

                String body = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
                );

                Map<String, String> data = new HashMap<>();

                for (String pair : body.split("&")) {
                    String[] parts = pair.split("=", 2);

                    if (parts.length == 2) {
                        data.put(
                            URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        );
                    }
                }

                JobDAO.addJob(
                    data.get("company"),
                    data.get("role"),
                    data.get("status"),
                    data.get("date"),
                    data.get("deadline"),
                    data.get("interview"),
                    data.get("result")
                );

                String response = "Application saved to database!";
                byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(200, bytes.length);

                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();

            } else {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        });

        server.createContext("/api/jobs/", exchange -> {

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Origin", "*"
    );

    exchange.getResponseHeaders().add(
        "Access-Control-Allow-Methods", "DELETE,PUT, OPTIONS"
    );

    if (exchange.getRequestMethod().equals("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return;
    }

    if (exchange.getRequestMethod().equals("DELETE")) {

        String path = exchange.getRequestURI().getPath();
        int id = Integer.parseInt(
            path.substring(path.lastIndexOf("/") + 1)
        );

        JobDAO.deleteJob(id);

        String response = "Application deleted successfully!";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(200, bytes.length);

        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }else if (exchange.getRequestMethod().equals("PUT")) {

    String path = exchange.getRequestURI().getPath();

    int id = Integer.parseInt(
        path.substring(path.lastIndexOf("/") + 1)
    );

    String body = new String(
        exchange.getRequestBody().readAllBytes(),
        StandardCharsets.UTF_8
    );

    Map<String, String> data = new HashMap<>();

    for (String pair : body.split("&")) {

        String[] parts = pair.split("=", 2);

        if (parts.length == 2) {
            data.put(
                URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
            );
        }
    }

    JobDAO.updateJob(
        id,
        data.get("company"),
        data.get("role"),
        data.get("status"),
        data.get("date")
    );

    String response = "Application updated successfully!";

    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

    exchange.sendResponseHeaders(200, bytes.length);

    OutputStream os = exchange.getResponseBody();
    os.write(bytes);
    os.close();

} else {
    exchange.sendResponseHeaders(405, -1);
    exchange.close();
}
});
server.start();

        System.out.println("API Server started!");
        System.out.println("Waiting for job applications...");
    }

    private static String escape(Object value) {
        if (value == null) {
            return "";
        }

        return value.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
    }
}
