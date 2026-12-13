package server;

import dataset.StudentDataset;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import recommendation.RecommendationService;
import records.Student;
import refiner.BandPredictor;
import tree.RandomForest;

import static org.junit.jupiter.api.Assertions.*;

class Assignment3ComponentTest {
    private static final Path MODEL_DIRECTORY = Path.of("code/model");
    private static final double[] HABITS = {7, 2, 8, 3, 4};
    private static final List<Student> PEERS = List.of(
            new Student(101, 8, 2, 7, 3, 4, 1, "High"),
            new Student(102, 9, 1, 7, 3, 4, 1, "High"),
            new Student(103, 10, 0, 7, 3, 4, 1, "High"));

    @TempDir
    Path temporaryFiles;

    @Test
    @DisplayName("CT-01: Saving and reloading the forest keeps all 100 predictions")
    void saveAndReloadForest() throws Exception {
        List<Student> training;
        try (Scanner csv = new Scanner(MODEL_DIRECTORY.resolve("training-students.csv"))) {
            training = new StudentDataset(csv).getStudents();
        }
        assertEquals(1900, training.size());
        RandomForest original = RandomForest.train(training, 10, 2, 5, 10, false, 0.5, new Random(42));
        Path modelFile = temporaryFiles.resolve("test-forest.ser");
        try (var output = new ObjectOutputStream(Files.newOutputStream(modelFile))) {
            output.writeObject(original);
        }
        RandomForest reloaded;
        try (var input = new ObjectInputStream(Files.newInputStream(modelFile))) {
            reloaded = (RandomForest) input.readObject();
        }

        List<String> rows = Files.readAllLines(MODEL_DIRECTORY.resolve("testing-students.csv"));
        assertEquals(101, rows.size(), "Expected a header and 100 held-out rows");
        for (int i = 1; i < rows.size(); i++) {
            String[] values = rows.get(i).split(",");
            Student user = new Student(Double.parseDouble(values[0]), Double.parseDouble(values[1]),
                    Double.parseDouble(values[2]), Double.parseDouble(values[3]), Double.parseDouble(values[4]),
                    Integer.parseInt(values[5]), null);
            assertEquals(original.predict(user), reloaded.predict(user), "Predictions differ at test row " + i);
        }
    }

    @Test
    @DisplayName("CT-02: Peer matching and gaps produce the expected recommendation")
    void buildRecommendationFromPeers() {
        var result = RecommendationService.generate(HABITS, "Medium", PEERS);
        assertEquals("High", result.targetBand());
        assertEquals(List.of(101, 102, 103), result.peers().stream().map(peer -> peer.studentId).toList());
        assertArrayEquals(new double[] {9, 1, 7, 3, 4}, result.originalPlan(), 0.0001);
        assertArrayEquals(new double[] {7, 9, 2}, result.gaps().get("studyHours"), 0.0001);
        assertEquals(3, result.recommendation().lines().count());
        assertTrue(result.recommendation().contains("Increase study hours by 2.00"), result.recommendation());
        assertTrue(result.recommendation().contains("Decrease extracurricular activity hours by 1.00"));
        assertTrue(result.recommendation().contains("Decrease sleep hours by 1.00"));
    }

    @Test
    @DisplayName("CT-03: Invalid input returns an error without asking for a prediction")
    void rejectInvalidInput() throws Exception {
        AtomicInteger modelCalls = new AtomicInteger();
        var response = submit(-1, user -> {
            modelCalls.incrementAndGet();
            return "Medium";
        });
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("between 0 and 24"));
        assertEquals(0, modelCalls.get());
        assertFalse(response.body().contains("\"predictedBand\""));
        assertFalse(Files.exists(temporaryFiles.resolve("submissions.csv")));
    }

    @Test
    @DisplayName("CT-04: A Medium prediction returns High peers, gaps, and advice")
    void returnMediumRecommendation() throws Exception {
        var response = submit(7, user -> "Medium");
        assertEquals(200, response.statusCode());
        String result = response.body();
        assertTrue(result.contains("\"predictedBand\":\"Medium\""));
        assertTrue(result.contains("\"targetBand\":\"High\""));
        assertTrue(result.contains("\"peerCount\":3"));
        assertTrue(result.contains("\"studyHours\":[7.0, 9.0, 2.0]"), "The website needs the correct study gap");
        assertTrue(result.contains("Increase study hours by 2.00"));
    }

    @Test
    @DisplayName("CT-05: A High prediction returns High peers and no higher plan")
    void returnHighMessage() throws Exception {
        var response = submit(7, user -> "High");
        assertEquals(200, response.statusCode());
        String result = response.body();
        assertTrue(result.contains("\"predictedBand\":\"High\""));
        assertTrue(result.contains("\"targetBand\":null"));
        assertTrue(result.contains("already in the highest performance band"));
        assertTrue(result.contains("\"peerCount\":3"));
        assertTrue(result.contains("\"studyHours\":[7.0, 9.0, 2.0]"));
        assertTrue(result.contains("\"originalPlan\":[]"));
        assertTrue(result.contains("\"refinedPlan\":null"));
    }

    // The web API fills the controller role from the plan. A fixed prediction makes
    // the case depend on how the parts fit together rather than model accuracy.
    private HttpResponse<String> submit(double studyHours, BandPredictor predictor) throws Exception {
        var server = StudentBandPredictionServer.createServer(new InetSocketAddress("127.0.0.1", 0),
                predictor, PEERS, temporaryFiles.resolve("submissions.csv"));
        server.start();
        try (HttpClient client = HttpClient.newHttpClient()) {
            URI endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/predict");
            String form = "studyHours=" + studyHours
                    + "&extracurricularHours=2&sleepHours=8&socialHours=3&physicalActivityHours=4&stressLevel=1";
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form)).build();
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } finally {
            server.stop(0);
        }
    }
}
