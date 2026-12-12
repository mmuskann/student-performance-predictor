package acceptance;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import records.Student;
import tree.RandomForest;

public class ModelAccuracyAcceptanceTest {
    private static final int MINIMUM_CORRECT = 70;

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Path modelFile = Path.of("code/model/random-forest.ser");
        Path testFile = Path.of("code/model/testing-students.csv");

        List<String> rows = Files.readAllLines(testFile);
        int studentCount = rows.size() - 1;

        if (studentCount != 100) {
            throw new AssertionError("Expected a header and 100 student rows.");
        }

        // Check the saved labels against GPA, independently of StudentDataset.toBand.
        List<String> testIds = Files.readAllLines(Path.of("code/model/testing-student-ids.txt"));
        if (testIds.size() != 100 || new HashSet<>(testIds).size() != 100) {
            throw new AssertionError("Expected 100 unique held-out student IDs.");
        }
        List<String> trainingRows = Files.readAllLines(Path.of("code/model/training-students.csv"));
        HashSet<String> trainingIds = new HashSet<>();
        for (String row : trainingRows.subList(1, trainingRows.size())) {
            trainingIds.add(row.split(",", 2)[0]);
        }
        if (trainingRows.size() != 1901 || trainingIds.size() != 1900
                || testIds.stream().anyMatch(trainingIds::contains)) {
            throw new AssertionError("Expected 1,900 unique training IDs with no overlap with the test set.");
        }
        System.out.println("Verified 1,900 training IDs and 100 separate held-out IDs.");
        Map<String, String[]> source = new HashMap<>();
        List<String> sourceRows = Files.readAllLines(Path.of("code/model/data/student_lifestyle_dataset.csv"));
        for (String row : sourceRows.subList(1, sourceRows.size())) {
            String[] columns = row.split(",", -1);
            source.put(columns[0], columns);
        }

        RandomForest forest;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(modelFile))) {
            forest = (RandomForest) input.readObject();
        }

        int correct = 0;
        String[] bands = {"Low", "Medium", "High"};
        int[][] confusion = new int[3][3];

        for (int row = 1; row < rows.size(); row++) {
            String[] columns = rows.get(row).split(",", -1);
            String expectedBand = columns[6];
            String[] original = source.get(testIds.get(row - 1));
            if (original == null) throw new AssertionError("Test student missing from source data.");
            double gpa = Double.parseDouble(original[6]);
            String requiredBand = gpa < 3.0 ? "Low" : gpa < 3.4 ? "Medium" : "High";
            if (!requiredBand.equals(expectedBand)) {
                throw new AssertionError("Saved test label does not match the 3.0/3.4 GPA cutoffs.");
            }
            for (int feature = 0; feature < 5; feature++) {
                if (Double.parseDouble(columns[feature]) != Double.parseDouble(original[feature + 1])) {
                    throw new AssertionError("Test habits differ from the frozen student's data.");
                }
            }
            int expectedStress = switch (original[7].trim()) {
                case "Low" -> 0;
                case "Moderate" -> 1;
                case "High" -> 2;
                default -> throw new AssertionError("Unknown stress level.");
            };
            if (Integer.parseInt(columns[5]) != expectedStress) {
                throw new AssertionError("Test stress differs from the source data.");
            }

            Student student = new Student(
                    Double.parseDouble(columns[0]),
                    Double.parseDouble(columns[1]),
                    Double.parseDouble(columns[2]),
                    Double.parseDouble(columns[3]),
                    Double.parseDouble(columns[4]),
                    Integer.parseInt(columns[5]),
                    null);

            String predictedBand = forest.predict(student);
            int actualIndex = List.of(bands).indexOf(expectedBand);
            int predictedIndex = List.of(bands).indexOf(predictedBand);
            if (predictedIndex < 0) throw new AssertionError("Unknown predicted band.");
            confusion[actualIndex][predictedIndex]++;
            if (expectedBand.equals(predictedBand)) {
                correct++;
            }
        }

        double accuracy = 100.0 * correct / studentCount;
        System.out.printf("Accuracy: %d/%d (%.1f%%)%n", correct, studentCount, accuracy);
        System.out.println("Actual band | Predicted Low | Predicted Medium | Predicted High | Correct in band");
        int majorityCount = 0;
        double balancedAccuracy = 0;
        for (int i = 0; i < bands.length; i++) {
            int total = confusion[i][0] + confusion[i][1] + confusion[i][2];
            if (total == 0) throw new AssertionError("Every band must appear in the test set.");
            balancedAccuracy += (double) confusion[i][i] / total / bands.length;
            majorityCount = Math.max(majorityCount, total);
            System.out.printf("%s | %d | %d | %d | %d/%d%n", bands[i],
                    confusion[i][0], confusion[i][1], confusion[i][2], confusion[i][i], total);
        }
        System.out.printf("Balanced accuracy (average correct rate across the three bands): %.1f%%%n",
                100 * balancedAccuracy);
        System.out.printf("Always guessing the most common test band: %d/%d (%.1f%%)%n",
                majorityCount, studentCount, 100.0 * majorityCount / studentCount);

        if (correct < MINIMUM_CORRECT) {
            System.err.println("AT-01 FAIL: expected at least " + MINIMUM_CORRECT
                    + " correct predictions, got " + correct + ".");
            System.exit(1);
        }

        System.out.println("Model accuracy acceptance test passed.");
    }
}
