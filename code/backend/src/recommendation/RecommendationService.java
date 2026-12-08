package recommendation;

import records.Student;
import java.util.List;
import java.util.Map;

public class RecommendationService {

    public record Result(
        String predictedBand,
        String targetBand,
        int peerCount,
        String recommendation,
        Map<String, double[]> gaps,
        double[] originalPlan
    ) {}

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

        // High-band users have no higher band.
        if (targetBand == null) {
            return new Result(
                predictedBand,
                null,
                0,
                "You are already in the highest performance band.",
                Map.of(),
                new double[0]
            );
        }

        List<Student> peers =
            NextBandPeers.findNextBandPeers(
                userHabits, predictedBand, students);

        // Handle cases with no matching students.
        if (peers.isEmpty()) {
            return new Result(
                predictedBand,
                targetBand,
                0,
                "No eligible next-band peers were found.",
                Map.of(),
                new double[0]
            );
        }

        Map<String, double[]> gaps =
            PerformanceGapAnalysis.calculateGaps(
                userHabits, peers);

        String advice =
            Recommendation.generateRecommendation(gaps);

        double[] plan =
            Recommendation.getOriginalPlan(gaps);

        return new Result(
            predictedBand,
            targetBand,
            peers.size(),
            advice,
            gaps,
            plan
        );
    }
}
