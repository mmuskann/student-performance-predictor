package recommendation;

import records.Student;
import java.util.List;
import java.util.LinkedHashMap;

public class PerformanceGapAnalysis {

    private static final String[] HABITS = {
        "studyHours",
        "extracurricularHours",
        "sleepHours",
        "socialHours",
        "physicalActivityHours"
    };

    public static double calculateAverage(
            List<Student> peers, int habitIndex) {

        if (peers == null || peers.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one peer is required");
        }

        if (habitIndex < 0 || habitIndex >= 5) {
            throw new IllegalArgumentException(
                "Invalid habit index");
        }

        double total = 0;

        for (Student student : peers) {

            double[] habits = {
                student.studyHours,
                student.extracurricularHours,
                student.sleepHours,
                student.socialHours,
                student.physicalActivityHours
            };

            total += habits[habitIndex];
        }

        return total / peers.size();
    }

    public static LinkedHashMap<String, double[]> calculateGaps(
            double[] userHabits, List<Student> peers) {

        if (userHabits == null || userHabits.length != 5) {
            throw new IllegalArgumentException(
                "Five habit values required");
        }

        LinkedHashMap<String, double[]> gaps =
            new LinkedHashMap<>();

        for (int i = 0; i < HABITS.length; i++) {

            double average = calculateAverage(peers, i);

            double gap = average - userHabits[i];

            gaps.put(HABITS[i], new double[] {
                userHabits[i],
                average,
                gap
            });
        }

        return gaps;
    }
}
