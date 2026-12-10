import records.Student;
import recommendation.PerformanceGapAnalysis;
import java.util.List;
import java.util.Arrays;
import java.util.Map;

public class PerformanceGapAnalysisTest {

    public static void main(String[] args) {

        double[] user = {4, 2, 7, 5, 2};

        List<Student> peers = List.of(
            new Student(1, 5, 1, 7, 2, 1, 0, "Medium"),
            new Student(2, 7, 3, 9, 4, 3, 2, "Medium")
        );

        Map<String, double[]> gaps =
            PerformanceGapAnalysis.calculateGaps(user, peers);

        check("UT-D01: Study average", 6.0,
            PerformanceGapAnalysis.calculateAverage(peers, 0));

        check("UT-D02: Extracurricular average", 2.0,
            PerformanceGapAnalysis.calculateAverage(peers, 1));

        check("UT-D03: Sleep average", 8.0,
            PerformanceGapAnalysis.calculateAverage(peers, 2));

        check("UT-D04: Social average", 3.0,
            PerformanceGapAnalysis.calculateAverage(peers, 3));

        check("UT-D05: Physical activity average", 2.0,
            PerformanceGapAnalysis.calculateAverage(peers, 4));

        check("UT-D06: Positive study gap",
            new double[]{4, 6, 2},
            gaps.get("studyHours"));

        check("UT-D07: Zero extracurricular gap",
            new double[]{2, 2, 0},
            gaps.get("extracurricularHours"));

        check("UT-D08: Negative social gap",
            new double[]{5, 3, -2},
            gaps.get("socialHours"));

        check("UT-D09: Sleep gap",
            new double[]{7, 8, 1},
            gaps.get("sleepHours"));

        check("UT-D10: Physical activity gap",
            new double[]{2, 2, 0},
            gaps.get("physicalActivityHours"));

        check("UT-D11: Exactly five habits",
            5, gaps.size());

        check("UT-D12: Single peer average", 5.0,
            PerformanceGapAnalysis.calculateAverage(
                List.of(peers.get(0)), 0));

        expectError("UT-D13: Empty peer list",
            () -> PerformanceGapAnalysis.calculateGaps(
                user, List.of()));

        expectError("UT-D14: Invalid habit index",
            () -> PerformanceGapAnalysis.calculateAverage(
                peers, 5));

        expectError("UT-D15: Invalid number of habits",
            () -> PerformanceGapAnalysis.calculateGaps(
                new double[]{4, 2}, peers));

        System.out.println("All 15 gap analysis tests passed.");
    }

    static void check(String name, Object expected,
                      Object actual) {

        boolean passed;

        if (expected instanceof double[]
                && actual instanceof double[]) {

            passed = Arrays.equals(
                (double[]) expected, (double[]) actual);

        } else {
            passed = expected.equals(actual);
        }

        if (!passed) {
            throw new AssertionError(name + " failed");
        }

        System.out.println("PASS: " + name);
    }

    static void expectError(String name, Runnable test) {

        try {
            test.run();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: " + name);
            return;
        }

        throw new AssertionError(
            name + ": Expected IllegalArgumentException");
    }
}
