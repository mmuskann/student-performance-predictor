package unit;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import dataset.StudentDataset;
import records.Student;

public class StudentDatasetTest {

    public static void main(String[] args) throws IOException {
        Path csvPath = Path.of("tests/fixtures/students-test.csv");

        try (Scanner dataFile = new Scanner(csvPath)) {
            StudentDataset dataset = new StudentDataset(dataFile);
            List<Student> students = dataset.getStudents();

            if (students.size() != 3) {
                throw new AssertionError("Expected 3 students but got " + students.size());
            }

            Student first = students.get(0);
            checkNumber("Study hours", 3.5, first.studyHours);
            checkNumber("Extracurricular hours", 1.5, first.extracurricularHours);
            checkNumber("Sleep hours", 8.0, first.sleepHours);
            checkNumber("Social hours", 2.5, first.socialHours);
            checkNumber("Physical activity hours", 4.0, first.physicalActivityHours);

            checkBand(first, "Low");
            checkBand(students.get(1), "Medium");
            checkBand(students.get(2), "High");

            checkNumber("Low stress", 0, first.stressLevel);
            checkNumber("Moderate stress", 1, students.get(1).stressLevel);
            checkNumber("High stress", 2, students.get(2).stressLevel);
        }

        System.out.println("StudentDataset tests passed.");
    }

    private static void checkBand(Student student, String expected) {
        if (!expected.equals(student.band)) {
            throw new AssertionError("Expected band " + expected + " but got " + student.band);
        }
    }

    private static void checkNumber(String field, double expected, double actual) {
        if (expected != actual) {
            throw new AssertionError(field + " expected " + expected + " but got " + actual);
        }
    }
}