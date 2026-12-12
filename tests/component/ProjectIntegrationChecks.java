package server;

import dataset.StudentDataset;
import java.io.ObjectInputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;
import recommendation.RecommendationService;
import records.Student;
import tree.RandomForest;

public class ProjectIntegrationChecks {
    private static final double[] LOW = {5.8, 0.4, 5.7, 5.3, 6.8};
    private static final double[] MEDIUM = {8.1, 0.3, 5.6, 0.3, 9.7};
    private static final double[] NO_PLAN = {7.3, 2.6, 7.6, 4.4, 2.1};
    private static final double[] HIGH = {9.8, 2.2, 9.7, 0.1, 2.2};
    private static final Pattern PEER = Pattern.compile(
            "\\{\"band\":\"(Low|Medium|High)\",\"hours\":\\[([^\\]]+)\\],\"stressLevel\":([012])\\}");
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Path data = args.length == 0 ? Path.of("code/model") : Path.of(args[0]);
        RandomForest forest;
        try (var input = new ObjectInputStream(Files.newInputStream(data.resolve("random-forest.ser")))) {
            forest = (RandomForest) input.readObject();
        }
        List<Student> training;
        try (var input = new Scanner(data.resolve("training-students.csv"))) {
            training = new StudentDataset(input).getStudents();
        }

        check("CT-08", "CSV loader skips missing values and assigns GPA bands", ProjectIntegrationChecks::checkCsv);
        check("CT-09", "Training and test files cover 2,000 separate student IDs", () -> checkSplit(data, training));
        check("CT-10", "Peer averages produce the correct increase and decrease advice",
                ProjectIntegrationChecks::checkRecommendation);
        check("CT-11", "The reloaded forest returns the expected three bands", () -> {
            require(forest.predict(student(LOW, 2)).equals("Low"), "Saved forest did not predict Low");
            require(forest.predict(student(MEDIUM, 2)).equals("Medium"), "Saved forest did not predict Medium");
            require(forest.predict(student(HIGH, 2)).equals("High"), "Saved forest did not predict High");
        });

        Path testLog = Files.createTempFile("project-component-", ".csv");
        var server = StudentBandPredictionServer.createServer(
                new InetSocketAddress("127.0.0.1", 0), forest::predict, training, testLog);
        server.start();
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        try {
            check("CT-01", "Page and recommendation scripts are served", () -> {
                require(get(base + "/").contains("id=\"prediction-form\""), "Prediction form missing");
                require(get(base + "/app.js").contains("/api/predict"), "Prediction request missing");
                require(get(base + "/recommendation-view.js").contains("displayPeerComparison"), "Peer comparison script missing");
                require(get(base + "/refined-plan-view.js").contains("displayRefinedPlan"), "Refiner script missing");
                require(get(base + "/refined-plan-chart.js").contains("renderRefinedPlanChart"), "Refiner chart missing");
            });
            check("CT-02", "Low prediction returns the 10 closest Medium students", () ->
                    checkPeers(predict(base, LOW, 2).body(), LOW, "Low", "Medium", training));
            check("CT-03", "Medium prediction returns the 10 closest High students", () ->
                    checkPeers(predict(base, MEDIUM, 2).body(), MEDIUM, "Medium", "High", training));
            check("CT-04", "Returned plan fits in 24 hours and reaches High", () -> {
                String result = predict(base, MEDIUM, 2).body();
                require(result.contains("\"found\":true"), "Expected a checked plan");
                var match = Pattern.compile("\"refinedPlan\":\\[([^\\]]+)\\]").matcher(result);
                require(match.find(), "Missing plan hours");
                double[] plan = readHours(match.group(1));
                require(plan.length == 5 && Arrays.stream(plan).sum() <= 24.0 + 1e-12,
                        "Expected five hours within the daily limit");
                require(Arrays.stream(plan).allMatch(hours -> hours >= 0 && hours <= 24
                        && Math.abs(hours * 100 - Math.round(hours * 100)) < 1e-8),
                        "Expected rounded, nonnegative hours");
                require(predict(base, plan, 2).body().contains("\"predictedBand\":\"High\""),
                        "Returned hours did not predict High");
            });
            check("CT-05", "No-plan case keeps its next-band peer comparison", () -> {
                String result = predict(base, NO_PLAN, 1).body();
                require(result.contains("\"found\":false") && result.contains("\"refinedPlan\":null"),
                        "Expected no plan for this case");
                checkPeers(result, NO_PLAN, "Medium", "High", training);
            });
            check("CT-06", "High prediction has no target, peers or new plan", () -> {
                String result = predict(base, HIGH, 2).body();
                require(result.contains("\"predictedBand\":\"High\"") && result.contains("\"targetBand\":null")
                        && result.contains("\"peers\":[]") && result.contains("\"peerCount\":0")
                        && result.contains("\"refinedPlan\":null"), "Expected no next-band data");
            });
            check("CT-07", "An over-24-hour input is rejected", () -> {
                long bytesBefore = Files.size(testLog);
                var result = predict(base, new double[] {8, 3, 8, 3, 3}, 2);
                require(result.statusCode() == 400 && result.body().contains("24 hours or less"),
                        "Expected HTTP 400 and the daily limit message");
                require(Files.size(testLog) == bytesBefore, "An invalid submission was saved");
            });
            check("CT-12", "A valid submission saves the habits and predicted band", () -> {
                var response = predict(base, HIGH, 2);
                require(response.statusCode() == 200, "The valid submission was rejected");
                var rows = Files.readAllLines(testLog);
                require(rows.get(0).endsWith("stressLevel,predictedBand"), "Submission header missing");
                require(rows.getLast().equals("9.8,2.2,9.7,0.1,2.2,2,High"),
                        "Saved hours or predicted band did not match the submission");
            });
        } finally {
            server.stop(0);
            Files.deleteIfExists(testLog);
        }
        System.out.println(passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void checkCsv() {
        String csv = """
                ID,Study,Extra,Sleep,Social,Physical,GPA,Stress
                1,7,1,8,2,3,2.99,Low
                2,7,1,8,2,3,3.00,Moderate
                3,7,1,8,2,3,3.39,Moderate
                4,7,1,8,2,3,3.40,High
                5,7,1,,2,3,3.40,High
                6,7,1,8,2,3,,High
                """;
        try (Scanner input = new Scanner(csv)) {
            List<Student> rows = new StudentDataset(input).getStudents();
            require(rows.size() == 4, "Expected four complete rows, got " + rows.size());
            require(rows.get(0).band.equals("Low"), "Expected 2.99 to be Low");
            require(rows.get(1).band.equals("Medium"), "Expected 3.00 to be Medium, got " + rows.get(1).band);
            require(rows.get(2).band.equals("Medium"), "Expected 3.39 to be Medium");
            require(rows.get(3).band.equals("High"), "Expected 3.40 to be High");
        }
    }

    private static void checkSplit(Path data, List<Student> training) throws Exception {
        Set<Integer> trainIds = new HashSet<>();
        for (Student student : training) {
            require(trainIds.add(student.studentId), "Repeated training student");
        }
        Set<Integer> testIds = new HashSet<>();
        for (String id : Files.readAllLines(data.resolve("testing-student-ids.txt"))) {
            int studentId = Integer.parseInt(id);
            require(testIds.add(studentId), "Repeated test student");
            require(!trainIds.contains(studentId), "Test student also appeared in training");
        }
        require(trainIds.size() == 1900 && testIds.size() == 100, "Expected 1,900 training and 100 test students");
        var originalRows = Files.readAllLines(data.resolve("data/student_lifestyle_dataset.csv"));
        var testRows = Files.readAllLines(data.resolve("testing-students.csv"));
        require(originalRows.size() == 2001 && testRows.size() == 101, "Unexpected number of data rows");
        for (String row : originalRows.subList(1, originalRows.size())) {
            int id = Integer.parseInt(row.split(",", 2)[0]);
            require(trainIds.contains(id) || testIds.contains(id), "Original record missing from split");
        }
    }

    private static void checkRecommendation() {
        double[] current = {6, 2, 8, 3, 4};
        List<Student> peers = List.of(
                new Student(1, 7, 2, 7, 3, 4, 1, "Medium"),
                new Student(2, 9, 2, 5, 3, 4, 1, "Medium"),
                new Student(3, 6, 2, 8, 3, 4, 1, "High"));
        var result = RecommendationService.generate(current, "Low", peers);
        require(result.peerCount() == 2, "Expected two next-band peers");
        require(Arrays.equals(result.originalPlan(), new double[] {8, 2, 6, 3, 4}),
                "Expected the two Medium schedules to average to 8 hours study and 6 hours sleep");
        require(Arrays.equals(result.gaps().get("studyHours"), new double[] {6, 8, 2}),
                "Study needs a 2-hour increase, got " + result.gaps().get("studyHours")[2]);
        require(result.recommendation().contains("Increase study hours by 2.00")
                && result.recommendation().contains("Decrease sleep hours by 2.00"),
                "Expected study to increase and sleep to decrease");
    }

    private static Student student(double[] habits, int stress) {
        return new Student(habits[0], habits[1], habits[2], habits[3], habits[4], stress, null);
    }

    private static void checkPeers(String response, double[] current, String startingBand,
            String targetBand, List<Student> training) {
        require(response.contains("\"predictedBand\":\"" + startingBand + "\""), "Unexpected starting band");
        require(response.contains("\"targetBand\":\"" + targetBand + "\""), "Unexpected target band");
        require(response.contains("\"peerCount\":10"), "Expected a peer count of 10");
        var actual = new ArrayList<double[]>();
        var stressLevels = new ArrayList<Integer>();
        var matches = PEER.matcher(response);
        while (matches.find()) {
            require(matches.group(1).equals(targetBand), "A peer was in the wrong band");
            actual.add(readHours(matches.group(2)));
            stressLevels.add(Integer.parseInt(matches.group(3)));
        }
        require(actual.size() == 10, "Expected 10 peer rows, got " + actual.size());
        var expected = training.stream().filter(student -> student.band.equals(targetBand))
                .sorted(Comparator.comparingDouble((Student student) -> distance(current, student))
                        .thenComparingInt(student -> student.studentId)).limit(10).toList();
        for (int i = 0; i < actual.size(); i++) {
            require(stressLevels.get(i) == expected.get(i).stressLevel, "Unexpected peer stress level");
            require(Arrays.equals(actual.get(i), habitsOf(expected.get(i))),
                    "Peer " + (i + 1) + " did not match the expected habit values");
        }
    }

    private static double distance(double[] current, Student student) {
        double[] peer = habitsOf(student);
        double sum = 0;
        for (int i = 0; i < current.length; i++) {
            double difference = current[i] - peer[i];
            sum += difference * difference;
        }
        return Math.sqrt(sum);
    }

    private static double[] habitsOf(Student student) {
        return new double[] {student.studyHours, student.extracurricularHours, student.sleepHours,
            student.socialHours, student.physicalActivityHours};
    }

    private static double[] readHours(String text) {
        return Arrays.stream(text.split(",")).mapToDouble(Double::parseDouble).toArray();
    }

    private static String get(String url) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).build();
        var response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        require(response.statusCode() == 200, "Expected HTTP 200 for " + url);
        return response.body();
    }

    private static HttpResponse<String> predict(String base, double[] hours, int stress) throws Exception {
        String form = "studyHours=" + hours[0] + "&extracurricularHours=" + hours[1]
                + "&sleepHours=" + hours[2] + "&socialHours=" + hours[3]
                + "&physicalActivityHours=" + hours[4] + "&stressLevel=" + stress;
        var request = HttpRequest.newBuilder(URI.create(base + "/api/predict"))
                .timeout(Duration.ofSeconds(10)).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void check(String id, String description, Test test) {
        try {
            test.run();
            passed++;
            System.out.println(id + " PASS " + description);
        } catch (Exception | AssertionError error) {
            failed++;
            System.out.println(id + " FAIL " + description + " (" + error.getMessage() + ")");
        }
    }

    private interface Test {
        void run() throws Exception;
    }
}
