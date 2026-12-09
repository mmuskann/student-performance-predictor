package training;

import dataset.StudentDataset;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import records.Student;
import tree.RandomForest;

public class TrainModel {

    public static void main(String[] args) throws IOException {
        Path csvPath = Path.of("code/model/data/student_lifestyle_dataset.csv");
        List<Student> students;

        try (Scanner dataFile = new Scanner(csvPath)) {
            StudentDataset dataset = new StudentDataset(dataFile);
            students = dataset.getStudents();
        }

        System.out.println("Loaded " + students.size() + " students.");

        int testSize = 10;
        if (students.size() <= testSize) {
            throw new IllegalArgumentException("Need more than 10 students to train and test.");
        }

        Collections.shuffle(students, new Random(42));

        int splitIndex = students.size() - testSize;
        List<Student> trainingStudents = students.subList(0, splitIndex);
        List<Student> testingStudents = students.subList(splitIndex, students.size());

        System.out.println("Training students: " + trainingStudents.size());
        System.out.println("Testing students: " + testingStudents.size());

        int numberOfTrees = 25;
        int featuresPerSplit = 2;
        RandomForest forest = RandomForest.train(
                trainingStudents, numberOfTrees, featuresPerSplit, new Random(42));

        int correct = 0;
        for (Student student : testingStudents) {
            String prediction = forest.predict(student);

            if (student.band.equals(prediction)) {
                correct++;
            }

            System.out.println("Expected " + student.band + ", predicted " + prediction);
        }

        double accuracy = 100.0 * correct / testingStudents.size();
        System.out.printf("Accuracy: %d/%d (%.1f%%)%n", correct, testingStudents.size(), accuracy);

        Path modelPath = Path.of("code/model/random-forest.ser");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(modelPath))) {
            output.writeObject(forest);
        }

        System.out.println("Saved model to " + modelPath);

        Path testingCsvPath = Path.of("code/model/testing-students.csv");
        List<String> rows = new ArrayList<>();
        rows.add("studyHours,extracurricularHours,sleepHours,socialHours,"
                + "physicalActivityHours,stressLevel,expectedBand");

        for (Student student : testingStudents) {
            rows.add(student.studyHours + ","
                    + student.extracurricularHours + ","
                    + student.sleepHours + ","
                    + student.socialHours + ","
                    + student.physicalActivityHours + ","
                    + student.stressLevel + ","
                    + student.band);
        }

        Files.write(testingCsvPath, rows);
        System.out.println("Saved held-out students to " + testingCsvPath);
    }
}