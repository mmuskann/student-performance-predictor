package recommendation;

import records.Student;
import java.util.List;
import java.util.Map;

public class RecommendationService {

    public record Result(
        String predictedBand,
        String targetBand,
        List<Student> peers,
        String recommendation,
        Map<String, double[]> gaps,
        double[] originalPlan
    ) {
        public int peerCount() {
            return peers.size();
        }
    }

    public static Result generate(
            double[] userHabits,
            String predictedBand,
            List<Student> students) {

        if (userHabits == null || userHabits.length != 5) {
            throw new IllegalArgumentException(
                "Five habit values required");
        }

        for (double hours : userHabits) {
            if (!Double.isFinite(hours) ||
                hours < 0 || hours > 24) {
                throw new IllegalArgumentException(
                    "Invalid habit hours");
            }
        }

        if (predictedBand == null || students == null) {
            throw new IllegalArgumentException(
                "Performance band and dataset are required");
        }

        String targetBand =
            NextBandPeers.nextBand(predictedBand);

        boolean highestBand = targetBand == null;
        String highestMessage = "You are already in the highest performance band.";
        List<Student> peers = highestBand
            ? NextBandPeers.findClosestPeers(userHabits, predictedBand, students)
            : NextBandPeers.findNextBandPeers(userHabits, predictedBand, students);

        // Handle cases with no matching students.
        if (peers.isEmpty()) {
            return new Result(
                predictedBand,
                targetBand,
                List.of(),
                highestBand ? highestMessage : "No eligible next-band peers were found.",
                Map.of(),
                new double[0]
            );
        }

        Map<String, double[]> gaps =
            PerformanceGapAnalysis.calculateGaps(
                userHabits, peers);

        String advice = highestBand ? highestMessage : Recommendation.generateRecommendation(gaps);
        double[] plan = highestBand ? new double[0] : Recommendation.getOriginalPlan(gaps);

        return new Result(
            predictedBand,
            targetBand,
            List.copyOf(peers),
            advice,
            gaps,
            plan
        );
    }
}
