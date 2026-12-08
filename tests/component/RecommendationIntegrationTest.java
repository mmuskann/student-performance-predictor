import records.Student;
import recommendation.NextBandPeers;
import recommendation.PerformanceGapAnalysis;
import recommendation.Recommendation;

import java.util.List;
import java.util.Map;
import java.util.Arrays;

public class RecommendationIntegrationTest {

    public static void main(String[] args) {

        double[] user = {4, 2, 7, 5, 2};

        List<Student> students = List.of(
            new Student(2, 7, 3, 9, 4, 3, 2, "Medium"),
            new Student(1, 5, 1, 7, 2, 1, 0, "Medium"),
            new Student(3, 6, 2, 8, 3, 2, 1, "High"),
            new Student(4, 4, 2, 7, 5, 2, 1, "Low")
        );

        // Test Low-band recommendation flow.
        List<Student> peers =
            NextBandPeers.findNextBandPeers(
                user, "Low", students);

        check("CT-01: Correct peers selected",
            peers.stream()
                .map(s -> s.studentId)
                .toList().equals(List.of(1, 2)));

        Map<String, double[]> gaps =
            PerformanceGapAnalysis.calculateGaps(
                user, peers);

        check("CT-02: Correct performance gaps",
            gaps.size() == 5
            && Arrays.equals(gaps.get("studyHours"),
                new double[]{4, 6, 2})
            && Arrays.equals(gaps.get("extracurricularHours"),
                new double[]{2, 2, 0})
            && Arrays.equals(gaps.get("sleepHours"),
                new double[]{7, 8, 1})
            && Arrays.equals(gaps.get("socialHours"),
                new double[]{5, 3, -2})
            && Arrays.equals(gaps.get("physicalActivityHours"),
                new double[]{2, 2, 0}));

        String advice =
            Recommendation.generateRecommendation(gaps);

        String expected = String.join(
            System.lineSeparator(),
            "Increase study hours by 2.00 to 6.00 hours per day.",
            "Increase sleep hours by 1.00 to 8.00 hours per day.",
            "Decrease social hours by 2.00 to 3.00 hours per day."
        );

        check("CT-03: Correct recommendation output",
            advice.equals(expected));

        check("CT-04: Correct original plan",
            Arrays.equals(
                Recommendation.getOriginalPlan(gaps),
                new double[]{6, 2, 8, 3, 2}));

        // Test Medium-band recommendation flow.
        List<Student> highPeers =
            NextBandPeers.findNextBandPeers(
                user, "Medium", students);

        Map<String, double[]> highGaps =
            PerformanceGapAnalysis.calculateGaps(
                user, highPeers);

        check("CT-05: Medium to High recommendation",
            highPeers.size() == 1
            && highPeers.get(0).studentId == 3
            && Arrays.equals(
                Recommendation.getOriginalPlan(highGaps),
                new double[]{6, 2, 8, 3, 2}));

        // Test when no higher band exists.
        check("CT-06: High band has no next-band peers",
            NextBandPeers.findNextBandPeers(
                user, "High", students).isEmpty());

        // Test when no eligible peers exist.
        check("CT-07: No eligible peers",
            NextBandPeers.findNextBandPeers(
                user, "Low",
                List.of(students.get(3))).isEmpty());

        System.out.println(
            "All 7 component integration tests passed.");
    }

    static void check(String name, boolean passed) {

        if (!passed) {
            throw new AssertionError(name + " failed");
        }

        System.out.println("PASS: " + name);
    }
}
