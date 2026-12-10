import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import records.Student;
import recommendation.RecommendationService;
import recommendation.RecommendationService.Result;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.StringJoiner;

public class RecommendationPreviewServer {

    // Synthetic records for integration testing only.
    private static final List<Student> STUDENTS = List.of(
        new Student(1, 5, 1, 7, 2, 1, 0, "Medium"),
        new Student(2, 7, 3, 9, 4, 1, 2, "Medium"),
        new Student(3, 6, 2, 8, 3, 2, 1, "High")
    );

    public static void main(String[] args)
            throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 8080), 0);

        server.createContext(
            "/api/recommendation-preview",
            RecommendationPreviewServer::handleRequest);
server.createContext("/", exchange ->
    serveFile(exchange,
        "tests/component/recommendation-preview.html",
        "text/html"));

server.createContext("/recommendation-chart.js", exchange ->
    serveFile(exchange,
        "code/frontend/recommendation-chart.js",
        "application/javascript"));

server.createContext("/recommendation-view.js", exchange ->
    serveFile(exchange,
        "code/frontend/recommendation-view.js",
        "application/javascript"));
                
        server.start();

        System.out.println(
            "Recommendation preview server is running.");

        System.out.println(
            "http://127.0.0.1:8080");

        System.out.println(
            "TEST MODE: No live Random Forest prediction.");
    }

    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        try {
            if (!exchange.getRequestMethod().equals("POST")) {
                send(exchange, 405,
                    "{\"error\":\"POST required\"}");
                return;
            }

            byte[] body = exchange.getRequestBody()
                .readNBytes(4097);

            if (body.length > 4096) {
                send(exchange, 413,
                    "{\"error\":\"Request too large\"}");
                return;
            }

            Map<String, String> input = parseInput(
                new String(body, StandardCharsets.UTF_8));

            String[] keys = {
                "studyHours",
                "extracurricularHours",
                "sleepHours",
                "socialHours",
                "physicalActivityHours"
            };

            double[] habits = new double[5];

            for (int i = 0; i < keys.length; i++) {
                habits[i] = Double.parseDouble(
                    input.getOrDefault(keys[i], ""));
            }

            if (Arrays.stream(habits).sum() - 24 > 1e-12) {
                throw new IllegalArgumentException(
                    "Total daily hours cannot exceed 24");
            }

            String stress = input.get("stressLevel");

            if (stress == null ||
                !List.of("0", "1", "2").contains(stress)) {

                throw new IllegalArgumentException(
                    "Invalid stress level");
            }

            // Supplied band for testing, not a prediction.
            String band = input.get("predictedBand");

            if (band == null ||
                !List.of("Low", "Medium", "High").contains(band)) {

                throw new IllegalArgumentException(
                    "Invalid performance band");
            }

            Result result = RecommendationService.generate(
                habits, band, STUDENTS);

            send(exchange, 200, toJson(result));

        } catch (IllegalArgumentException e) {

            send(exchange, 400,
                "{\"error\":" + quote(e.getMessage()) + "}");

        } finally {
            exchange.close();
        }
    }

    private static Map<String, String> parseInput(String body) {

        Map<String, String> input = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                input.put(
                    URLDecoder.decode(
                        parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(
                        parts[1], StandardCharsets.UTF_8));
            }
        }

        return input;
    }

    private static String toJson(Result result) {

        StringJoiner gaps = new StringJoiner(",", "{", "}");

        for (Map.Entry<String, double[]> entry :
                result.gaps().entrySet()) {

            gaps.add(quote(entry.getKey()) + ":" +
                Arrays.toString(entry.getValue()));
        }

        return "{"
            + "\"preview\":true,"
            + "\"predictedBand\":" + quote(result.predictedBand()) + ","
            + "\"targetBand\":" + quote(result.targetBand()) + ","
            + "\"peerCount\":" + result.peerCount() + ","
            + "\"recommendation\":" + quote(result.recommendation()) + ","
            + "\"gaps\":" + gaps + ","
            + "\"originalPlan\":" + Arrays.toString(result.originalPlan())
            + "}";
    }

    private static String quote(String value) {

        if (value == null) {
            return "null";
        }

        StringBuilder escaped = new StringBuilder("\"");

        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (c < 32) {
                        escaped.append(
                            String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }

        return escaped.append('"').toString();
    }

    private static void send(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
    private static void serveFile(
        HttpExchange exchange,
        String filename,
        String contentType) throws IOException {

    try {
        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405,
                "{\"error\":\"GET required\"}");
            return;
        }

        Path file = Path.of(filename);

        if (!Files.isRegularFile(file)) {
            send(exchange, 404,
                "{\"error\":\"File not found\"}");
            return;
        }

        byte[] bytes = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
            "Content-Type",
            contentType + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);

    } finally {
        exchange.close();
    }
}
}
