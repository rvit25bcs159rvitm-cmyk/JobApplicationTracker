import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;
import java.security.*;

public class ApiServer {

    private static final Map<String, Integer> sessions =
            new HashMap<>();

    public static void main(String[] args) throws Exception {

        int port = Integer.parseInt(
                System.getenv().getOrDefault("PORT", "8080"));

        HttpServer server = HttpServer.create(
                new InetSocketAddress(port), 0);

        // TEST API
        server.createContext("/api/test", exchange -> {
            cors(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            sendText(exchange, 200,
                    "Java Backend Connected Successfully!");
        });

        // REGISTER
        server.createContext("/api/register", exchange -> {
            cors(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                Map<String, String> data = readData(exchange);

                boolean success = AuthDAO.register(
                        data.get("name"),
                        data.get("email"),
                        data.get("password"));

                if (success) {
                    sendText(exchange, 200,
                            "Registration successful!");
                } else {
                    sendText(exchange, 400,
                            "Registration failed. Check your details or email.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400, "Registration failed!");
            }
        });

        // LOGIN
        server.createContext("/api/login", exchange -> {
            cors(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                Map<String, String> data = readData(exchange);

                String email = data.get("email");
                String password = data.get("password");

                boolean success = AuthDAO.login(email, password);

                if (!success) {
                    sendJson(exchange, 401,
                            "{\"message\":\"Invalid email or password\"}");
                    return;
                }

                Map<String, Object> user =
                        JobDAO.findUser(email);

                if (user == null) {
                    sendJson(exchange, 401,
                            "{\"message\":\"User not found\"}");
                    return;
                }

                int userId = ((Number) user.get("id")).intValue();

                String token = createSession(userId);

                sendJson(exchange, 200,
                        "{\"message\":\"Login successful\","
                        + "\"token\":\"" + token + "\"}");

            } catch (Exception e) {
                e.printStackTrace();
                sendJson(exchange, 500,
                        "{\"message\":\"Login failed\"}");
            }
        });

        // VIEW AND ADD APPLICATIONS
        server.createContext("/api/jobs", exchange -> {
            cors(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            Integer userId = getUserId(exchange);

            if (userId == null) {
                sendJson(exchange, 401,
                        "{\"message\":\"Please login first\"}");
                return;
            }

            try {
                if (exchange.getRequestMethod().equals("GET")) {

                    List<Map<String, Object>> jobs =
                            JobDAO.getAllJobs(userId);

                    sendJson(exchange, 200, jobsToJson(jobs));

                } else if (exchange.getRequestMethod().equals("POST")) {

                    Map<String, String> data = readData(exchange);

                    JobDAO.addJob(
                            userId,
                            data.get("company"),
                            data.get("role"),
                            data.get("status"),
                            data.get("date"),
                            data.get("deadline"),
                            data.get("interview"),
                            data.get("result"));

                    sendJson(exchange, 200,
                            "{\"message\":\"Application saved\"}");

                } else {
                    sendText(exchange, 405, "Method not allowed");
                }
                } catch (Exception e) {
    e.printStackTrace();

    sendJson(exchange, 500,
            "{\"message\":\"Database error: "
            + escape(e.getMessage()) + "\"}");
}
        });

        // UPDATE AND DELETE APPLICATIONS
        server.createContext("/api/jobs/", exchange -> {
            cors(exchange);

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            Integer userId = getUserId(exchange);

            if (userId == null) {
                sendJson(exchange, 401,
                        "{\"message\":\"Please login first\"}");
                return;
            }

            try {
                String path = exchange.getRequestURI().getPath();

                int id = Integer.parseInt(
                        path.substring(path.lastIndexOf("/") + 1));

                if (exchange.getRequestMethod().equals("DELETE")) {

                    JobDAO.deleteJob(id, userId);

                    sendJson(exchange, 200,
                            "{\"message\":\"Application deleted\"}");

                } else if (exchange.getRequestMethod().equals("PUT")) {

                    Map<String, String> data = readData(exchange);

                    JobDAO.updateJob(
                            id,
                            userId,
                            data.get("company"),
                            data.get("role"),
                            data.get("status"),
                            data.get("date"));

                    sendJson(exchange, 200,
                            "{\"message\":\"Application updated\"}");

                } else {
                    sendText(exchange, 405, "Method not allowed");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendJson(exchange, 500,
                        "{\"message\":\"Update failed\"}");
            }
        });

        server.start();

        System.out.println("Secure Job Tracker API started!");
        System.out.println("Waiting for requests...");
    }

    // CORS
    private static void cors(HttpExchange exchange) {

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers",
                "Content-Type, Authorization");
    }

    // READ FORM DATA
    private static Map<String, String> readData(
            HttpExchange exchange) throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                data.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }

        return data;
    }

    // CREATE LOGIN TOKEN
   private static String createSession(int userId) {

    String token = UUID.randomUUID().toString();

    sessions.put(token, userId);

    System.out.println("LOGIN: Session created");
    System.out.println("LOGIN: Total sessions = " + sessions.size());

    return token;
}

    // IDENTIFY LOGGED-IN USER
    private static Integer getUserId(HttpExchange exchange) {

    String auth = exchange.getRequestHeaders()
            .getFirst("Authorization");

    if (auth == null || !auth.startsWith("Bearer ")) {
        System.out.println("DEBUG: Authorization header missing");
        return null;
    }

    String token = auth.substring(7);

    Integer userId = sessions.get(token);

    System.out.println("DEBUG: Authorization header received");
    System.out.println("DEBUG: Token found in sessions: " + (userId != null));

    return userId;
}

    // CONVERT APPLICATIONS TO JSON
    private static String jobsToJson(
            List<Map<String, Object>> jobs) {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < jobs.size(); i++) {

            Map<String, Object> job = jobs.get(i);

            if (i > 0) json.append(",");

            json.append("{");

            String[] fields = {
                    "id", "company", "role", "status",
                    "date", "deadline", "interview", "result"
            };

            for (int j = 0; j < fields.length; j++) {

                String field = fields[j];

                if (j > 0) json.append(",");

                json.append("\"").append(field).append("\":");

                Object value = job.get(field);

                if (field.equals("id")) {
                    json.append(value);
                } else {
                    json.append("\"").append(escape(value)).append("\"");
                }
            }

            json.append("}");
        }

        return json.append("]").toString();
    }

    private static String escape(Object value) {

        if (value == null) return "";

        return value.toString()
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // SEND TEXT RESPONSE
    private static void sendText(
            HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // SEND JSON RESPONSE
    private static void sendJson(
            HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
