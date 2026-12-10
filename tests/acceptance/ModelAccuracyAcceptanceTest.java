package acceptance;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import records.Student;
import tree.RandomForest;

public class ModelAccuracyAcceptanceTest {

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Path modelFile = Path.of("code/model/random-forest.ser");
        Path testFile = Path.of("code/model/testing-students.csv");

        List<String> rows = Files.readAllLines(testFile);
        int studentCount = rows.size() - 1;

        if (studentCount != 400) {
            throw new AssertionError("Expected a header and 400 student rows.");
        }

        RandomForest forest;
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(modelFile))) {
            forest = (RandomForest) input.readObject();
        }

        int correct = 0;

        for (int row = 1; row < rows.size(); row++) {
            String[] columns = rows.get(row).split(",", -1);
            String expectedBand = columns[6];

            Student student = new Student(
                    Double.parseDouble(columns[0]),
                    Double.parseDouble(columns[1]),
                    Double.parseDouble(columns[2]),
                    Double.parseDouble(columns[3]),
                    Double.parseDouble(columns[4]),
                    Integer.parseInt(columns[5]),
                    null);

            String predictedBand = forest.predict(student);
            if (expectedBand.equals(predictedBand)) {
                correct++;
            }
        }

        double accuracy = 100.0 * correct / studentCount;
        System.out.printf("Accuracy: %d/%d (%.1f%%)%n", correct, studentCount, accuracy);

        if (correct < 320) {
            throw new AssertionError("Expected at least 320 correct predictions, but got " + correct);
        }

        System.out.println("Model accuracy acceptance test passed.");
    }
}