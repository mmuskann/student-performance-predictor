package unit;

import java.util.List;
import java.util.Random;

import records.Student;
import tree.RandomForest;

public class RandomForestTest {

    public static void main(String[] args) {
        testMajorityVote();
        testTieGoesToLow();

        System.out.println("All RandomForest tests passed.");
    }

    private static void testMajorityVote() {
        List<Student> students = List.of(makeStudent("Low"), makeStudent("High"));
        Random sampleOrder = fixedRandom(0, 0, 1, 1, 1, 1);
        RandomForest forest = RandomForest.train(students, 3, 6, sampleOrder);

        String prediction = forest.predict(makeStudent("Medium"));
        checkPrediction("Majority vote", "High", prediction);
    }

    private static void testTieGoesToLow() {
        List<Student> students = List.of(makeStudent("Low"), makeStudent("High"));
        Random sampleOrder = fixedRandom(0, 0, 1, 1);
        RandomForest forest = RandomForest.train(students, 2, 6, sampleOrder);

        String prediction = forest.predict(makeStudent("Medium"));
        checkPrediction("Tie goes to Low", "Low", prediction);
    }

    private static Student makeStudent(String band) {
        return new Student(5.0, 2.0, 8.0, 2.0, 1.0, 2, band);
    }

    private static Random fixedRandom(int... indexes) {
        return new Random() {
            private int position = 0;

            @Override
            public int nextInt(int bound) {
                return indexes[position++];
            }
        };
    }

    private static void checkPrediction(String testName, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(testName + " expected " + expected + " but got " + actual);
        }

        System.out.println(testName + " test passed.");
    }
}