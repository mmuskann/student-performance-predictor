package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import records.Student;
import dataset.StudentDataset;
import recommendation.RecommendationService;
import recommendation.RecommendationService.Result;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.StringJoiner;
import tree.RandomForest;

public class StudentBandPredictionServer {

    private static final Path MODEL_FILE = Path.of("code/model/random-forest.ser");
    private static final Path SUBMISSIONS_FILE = Path.of("code/model/user-submissions.csv");
    private static final Path FRONTEND_FOLDER = Path.of("code/frontend");

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        RandomForest forest;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(MODEL_FILE))) {
            forest = (RandomForest) input.readObject();
        }

        List<Student> peers = loadRecommendationPeers();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);

        server.createContext("/api/predict", exchange -> predict(exchange, forest, peers));
        server.createContext("/recommendation-chart.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("recommendation-chart.js"),
                        "text/javascript"));
        server.createContext("/recommendation-view.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("recommendation-view.js"),
                        "text/javascript"));
        server.createContext("/app.js", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("app.js"), "text/javascript"));
        server.createContext("/", exchange ->
                sendFile(exchange, FRONTEND_FOLDER.resolve("index.html"), "text/html"));

        server.start();
        System.out.println("Open http://127.0.0.1:8080");
    }

    private static void predict(HttpExchange exchange, RandomForest forest, List<Student> peers) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "POST");
            send(exchange, 405, "text/plain", "Use POST to submit a prediction.");
            return;
        }

        Student student;
        try (var input = exchange.getRequestBody()) {
            byte[] body = input.readNBytes(4097);
            if (body.length > 4096) {
                send(exchange, 413, "text/plain", "The submission is too large.");
                return;
            }

            student = readStudent(new String(body, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException error) {
            send(exchange, 400, "text/plain", error.getMessage());
            return;
        }

        String band = forest.predict(student);
        double[] habits = {
            student.studyHours,
            student.extracurricularHours,
            student.sleepHours,
            student.socialHours,
            student.physicalActivityHours
        };
        Result recommendation = RecommendationService.generate(
                habits, band, peers);

        try {
            saveSubmission(student, band);
        } catch (IOException error) {
            System.err.println("Could not save submission: " + error.getMessage());
            send(exchange, 500, "text/plain", "Could not save your answers. Please try again.");
            return;
        }

        send(exchange, 200, "application/json", toJson(recommendation));
    }

    private static List<Student> loadRecommendationPeers() throws IOException {
        List<Student> students;
        try (Scanner input = new Scanner(
                Path.of("code/model/data/student_lifestyle_dataset.csv"))) {
            students = new StudentDataset(input).getStudents();
        }
        if (students.size() < 2) {
            throw new IllegalArgumentException("Need at least two dataset records.");
        }

        // Match TrainModel's seed and split; keep held-out records out of the pool.
        Collections.shuffle(students, new Random(42));
        int splitIndex = (int) (students.size() * 0.80);
        return List.copyOf(students.subList(0, splitIndex));
    }

    private static String toJson(Result result) {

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

        double study = readHours(fields, "studyHours");
        double extracurricular = readHours(fields, "extracurricularHours");
        double sleep = readHours(fields, "sleepHours");
        double social = readHours(fields, "socialHours");
        double physical = readHours(fields, "physicalActivityHours");

        double totalHours = study + extracurricular + sleep + social + physical;
        if (totalHours - 24 > 1e-12) {
            throw new IllegalArgumentException("Your five activities must add up to 24 hours or less.");
        }

        String stress = fields.getOrDefault("stressLevel", "");
        if (!stress.equals("0") && !stress.equals("1") && !stress.equals("2")) {
            throw new IllegalArgumentException("Select a valid stress level.");
        }

        return new Student(study, extracurricular, sleep, social, physical,
                Integer.parseInt(stress), null);
    }

    private static double readHours(Map<String, String> fields, String name) {
        double hours;
        try {
            hours = Double.parseDouble(fields.getOrDefault(name, ""));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a number for each activity.");
        }

        if (!Double.isFinite(hours) || hours < 0 || hours > 24) {
            throw new IllegalArgumentException("Each activity must be between 0 and 24 hours.");
        }

        return hours;
    }

    private static synchronized void saveSubmission(Student student, String band) throws IOException {
        String row = student.studyHours + "," + student.extracurricularHours + ","
                + student.sleepHours + "," + student.socialHours + ","
                + student.physicalActivityHours + "," + student.stressLevel + "," + band + "\n";

        if (!Files.exists(SUBMISSIONS_FILE) || Files.size(SUBMISSIONS_FILE) == 0) {
            row = "studyHours,extracurricularHours,sleepHours,socialHours,"
                    + "physicalActivityHours,stressLevel,predictedBand\n" + row;
        }

        Files.writeString(SUBMISSIONS_FILE, row, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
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