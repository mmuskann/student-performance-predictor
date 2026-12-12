package training;

import dataset.StudentDataset;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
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

        if (students.size() != 2000) {
            throw new IllegalArgumentException("This split requires the original 2,000 complete records.");
        }

        System.out.println("Loaded " + students.size() + " students.");

        Set<Integer> seenIds = new HashSet<>();
        for (Student student : students) {
            if (!seenIds.add(student.studentId)) {
                throw new IllegalArgumentException("Repeated student ID " + student.studentId);
            }
        }
        Collections.shuffle(students, new Random(42));

        List<Student> trainingStudents = new ArrayList<>(students.subList(0, 1600));
        List<Student> testingStudents = new ArrayList<>();
        List<String> testIds = new ArrayList<>();
        List<String> splitLog = new ArrayList<>();
        splitLog.add("studentId,band,group");
        for (Student student : trainingStudents) {
            splitLog.add(student.studentId + "," + student.band + ",original-training");
        }

        // The original shuffle put these 400 last. Keep a fixed number in each band.
        int lowLeft = 33;
        int mediumLeft = 50;
        int highLeft = 17;
        for (Student student : students.subList(1600, students.size())) {
            boolean keepForTest = false;
            if (student.band.equals("Low") && lowLeft > 0) {
                lowLeft--;
                keepForTest = true;
            } else if (student.band.equals("Medium") && mediumLeft > 0) {
                mediumLeft--;
                keepForTest = true;
            } else if (student.band.equals("High") && highLeft > 0) {
                highLeft--;
                keepForTest = true;
            }
            if (keepForTest) {
                testingStudents.add(student);
                testIds.add(String.valueOf(student.studentId));
                splitLog.add(student.studentId + "," + student.band + ",test");
            } else {
                trainingStudents.add(student);
                splitLog.add(student.studentId + "," + student.band + ",added-training");
            }
        }
        if (trainingStudents.size() != 1900 || testingStudents.size() != 100) {
            throw new IllegalStateException("Check the band counts before training.");
        }
        Files.write(Path.of("code/model/student-split.csv"), splitLog);
        Files.write(Path.of("code/model/testing-student-ids.txt"), testIds);

        // Save the cleaned training rows for the peer recommendations.
        Set<Integer> trainingIds = new HashSet<>();
        for (Student student : trainingStudents) {
            trainingIds.add(student.studentId);
        }
        List<String> sourceRows = Files.readAllLines(csvPath);
        List<String> trainingRows = new ArrayList<>();
        trainingRows.add(sourceRows.get(0) + ",Band");
        for (String row : sourceRows.subList(1, sourceRows.size())) {
            String[] columns = row.split(",", -1);
            if (trainingIds.contains(Integer.parseInt(columns[0]))) {
                double gpa = Double.parseDouble(columns[6]);
                trainingRows.add(row + "," + StudentDataset.toBand(gpa));
            }
        }
        Files.write(Path.of("code/model/training-students.csv"), trainingRows);

        int numberOfTrees = 100;
        int featuresPerSplit = 2;
        int maxDepth = 5;
        int minSamplesSplit = 10;
        double weightStrength = 0.5;
        RandomForest forest = RandomForest.train(trainingStudents, numberOfTrees, featuresPerSplit,
                maxDepth, minSamplesSplit, false, weightStrength, new Random(42));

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