package recommendation;

import records.Student;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NextBandPeers {

    public static double calculateDistance(
            double[] userHabits, Student student) {

        if (userHabits == null || userHabits.length != 5) {
            throw new IllegalArgumentException(
                "Five habit values required");
        }

        double[] peerHabits = {
            student.studyHours,
            student.extracurricularHours,
            student.sleepHours,
            student.socialHours,
            student.physicalActivityHours
        };

        double sum = 0;

        for (int i = 0; i < 5; i++) {
            double difference = userHabits[i] - peerHabits[i];
            sum += difference * difference;
        }

        return Math.sqrt(sum);
    }

    public static String nextBand(String band) {
        switch (band) {
            case "Low": return "Medium";
            case "Medium": return "High";
            case "High": return null;
            default:
                throw new IllegalArgumentException(
                    "Unknown band: " + band);
        }
    }

    public static ArrayList<Student> findNextBandPeers(
            double[] userHabits, String predictedBand, List<Student> students) {
        String targetBand = nextBand(predictedBand);
        return targetBand == null ? new ArrayList<>() : findClosestPeers(userHabits, targetBand, students);
    }

    public static ArrayList<Student> findClosestPeers(
            double[] userHabits, String band, List<Student> students) {
        ArrayList<Student> peers = new ArrayList<>();
        for (Student student : students) {
            if (band.equals(student.band)) {
                peers.add(student);
            }
        }

        peers.sort(Comparator.comparingDouble((Student student) -> calculateDistance(userHabits, student))
                .thenComparingInt(student -> student.studentId));
        int limit = Math.min(10, peers.size());
        return new ArrayList<>(peers.subList(0, limit));
    }
}
