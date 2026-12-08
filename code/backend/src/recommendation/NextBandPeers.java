package recommendation;

import records.Student;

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
}
