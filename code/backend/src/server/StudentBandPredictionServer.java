package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import records.Student;
import dataset.StudentDataset;
import recommendation.RecommendationService;
import recommendation.RecommendationService.Result;
import refiner.BandPredictor;
import refiner.PlanRefiner;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.StringJoiner;
import tree.RandomForest;

public class StudentBandPredictionServer {

    private static final Path MODEL_FILE = Path.of("code/model/random-forest.ser");
    private static final Path SUBMISSIONS_FILE = Path.of("code/model/user-submissions.csv");
    private static final Path FRONTEND_FOLDER = Path.of("code/frontend");

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        RandomForest forest;
        List<Student> peers;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(MODEL_FILE))) {
            forest = (RandomForest) input.readObject();
            peers = loadRecommendationPeers();
        } catch (NoSuchFileException error) {
            System.err.println("Missing required file: " + error.getFile() + ". Restore it and run the app again.");
            System.exit(1);
            return;
        }

        HttpServer server = createServer(new InetSocketAddress("127.0.0.1", 8080),
                forest::predict, peers, SUBMISSIONS_FILE);
        server.start();
        System.out.println("Open http://127.0.0.1:8080");
    }

    static HttpServer createServer(InetSocketAddress address, BandPredictor predictor,
            List<Student> peers, Path submissionsFile) throws IOException {
        HttpServer server = HttpServer.create(address, 0);
        server.createContext("/api/predict", exchange -> predict(exchange, predictor, peers, submissionsFile));
        server.createContext("/api/check-plan", exchange -> checkPlan(exchange, predictor));
        server.createContext("/recommendation-chart.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("recommendation-chart.js"),
                        "text/javascript"));
        server.createContext("/recommendation-view.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("recommendation-view.js"),
                        "text/javascript"));
        server.createContext("/refined-plan-chart.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("refined-plan-chart.js"),
                        "text/javascript"));
        server.createContext("/refined-plan-view.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("refined-plan-view.js"),
                        "text/javascript"));
        server.createContext("/app.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("app.js"), "text/javascript"));
        server.createContext("/style.css", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("style.css"), "text/css"));
        server.createContext("/study-desk.svg", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("study-desk.svg"), "image/svg+xml"));
        server.createContext("/", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("index.html"), "text/html"));

        return server;
    }

    private static void predict(HttpExchange exchange, BandPredictor predictor, List<Student> peers,
            Path submissionsFile) throws IOException {
        Student student = readSubmission(exchange);
        if (student == null) {
            return;
        }

        String band = predictor.predict(student);
        double[] habits = habitsOf(student);
        Result recommendation = RecommendationService.generate(habits, band, peers);
        double[] refinedPlan = null;
        if (recommendation.targetBand() != null && recommendation.peerCount() > 0) {
            refinedPlan = PlanRefiner.findPlan(student, recommendation.peers(), recommendation.targetBand(),
                    predictor);
        }

        try {
            saveSubmission(student, band, submissionsFile);
        } catch (IOException error) {
            System.err.println("Could not save submission: " + error.getMessage());
            send(exchange, 500, "text/plain", "Could not save your answers. Please try again.");
            return;
        }

        send(exchange, 200, "application/json", toJson(recommendation, refinedPlan, habits));
    }

    private static void checkPlan(HttpExchange exchange, BandPredictor predictor) throws IOException {
        Student student = readSubmission(exchange);
        if (student != null) {
            send(exchange, 200, "application/json", "{\"predictedBand\":" + quote(predictor.predict(student)) + "}");
        }
    }

    private static Student readSubmission(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "POST");
            send(exchange, 405, "text/plain", "Use POST to submit a prediction.");
            return null;
        }

        try (var input = exchange.getRequestBody()) {
            byte[] body = input.readNBytes(4097);
            if (body.length > 4096) {
                send(exchange, 413, "text/plain", "The submission is too large.");
                return null;
            }

            return readStudent(new String(body, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException error) {
            send(exchange, 400, "text/plain", error.getMessage());
            return null;
        }
    }

    private static List<Student> loadRecommendationPeers() throws IOException {
        try (Scanner input = new Scanner(Path.of("code/model/training-students.csv"))) {
            return new StudentDataset(input).getStudents();
        }
    }

    private static String toJson(Result result, double[] refinedPlan, double[] habits) {

        StringJoiner gaps = new StringJoiner(",", "{", "}");

        for (Map.Entry<String, double[]> entry :
                result.gaps().entrySet()) {

            gaps.add(quote(entry.getKey()) + ":" +
                Arrays.toString(entry.getValue()));
        }

        return "{"
            + "\"predictedBand\":" + quote(result.predictedBand()) + ","
            + "\"targetBand\":" + quote(result.targetBand()) + ","
            + "\"peerCount\":" + result.peerCount() + ","
            + "\"peers\":" + peerListJson(result.peers()) + ","
            + "\"recommendation\":" + quote(result.recommendation()) + ","
            + "\"gaps\":" + gaps + ","
            + "\"originalPlan\":" + Arrays.toString(result.originalPlan()) + ","
            + "\"found\":" + (refinedPlan != null) + ","
            + "\"refinedPlan\":" + Arrays.toString(refinedPlan)
            + (refinedPlan == null ? "" :
                ",\"originalAdjustment\":" + PlanRefiner.calculateAdjustment(result.originalPlan(), habits) +
                ",\"refinedAdjustment\":" + PlanRefiner.calculateAdjustment(refinedPlan, habits))
            + "}";
    }

    private static String peerListJson(List<Student> peers) {
        StringJoiner rows = new StringJoiner(",", "[", "]");
        for (int i = 0; i < peers.size(); i++) {
            Student peer = peers.get(i);
            rows.add("{\"band\":" + quote(peer.band) + ",\"hours\":" + Arrays.toString(habitsOf(peer))
                    + ",\"stressLevel\":" + peer.stressLevel + "}");
        }
        return rows.toString();
    }

    private static double[] habitsOf(Student student) {
        return new double[] {student.studyHours, student.extracurricularHours,
            student.sleepHours, student.socialHours, student.physicalActivityHours};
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

    private static Student readStudent(String body) {
        Map<String, String> fields = new HashMap<>();

        for (String field : body.split("&")) {
            String[] pair = field.split("=", 2);
            if (pair.length == 2) {
                String name = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                fields.put(name, value);
            }
        }

        return InputValidator.validate(fields);
    }

    private static synchronized void saveSubmission(Student student, String band, Path submissionsFile)
            throws IOException {
        String row = student.studyHours + "," + student.extracurricularHours + ","
                + student.sleepHours + "," + student.socialHours + ","
                + student.physicalActivityHours + "," + student.stressLevel + "," + band + "\n";

        if (!Files.exists(submissionsFile) || Files.size(submissionsFile) == 0) {
            row = "studyHours,extracurricularHours,sleepHours,socialHours,"
                    + "physicalActivityHours,stressLevel,predictedBand\n" + row;
        }

        Files.writeString(submissionsFile, row, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static void sendFile(HttpExchange exchange, Path file, String contentType)
            throws IOException {
        if (Files.isRegularFile(file)) {
            send(exchange, 200, contentType, Files.readString(file));
        } else {
            send(exchange, 404, "text/plain", "File not found.");
        }
    }

    private static void send(HttpExchange exchange, int status, String contentType, String text)
            throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
