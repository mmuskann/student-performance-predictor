import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import static org.junit.jupiter.api.Assertions.*;
import records.Student;
import recommendation.RecommendationService;
import recommendation.RecommendationService.Result;

import java.util.List;
import java.util.Arrays;

public class RecommendationServiceTest {

    private final java.util.ArrayList<DynamicTest> cases = new java.util.ArrayList<>();

    @TestFactory
    java.util.List<DynamicTest> cases() {

        double[] user = {4, 2, 7, 5, 2};

        List<Student> students = List.of(
            new Student(1, 5, 1, 7, 2, 1, 0, "Medium"),
            new Student(2, 7, 3, 9, 4, 1, 2, "Medium"),
            new Student(3, 6, 2, 8, 3, 2, 1, "High"),
            new Student(4, 4, 2, 7, 5, 2, 1, "Low")
        );

        Result result = RecommendationService.generate(
            user, "Low", students);

        check("UT-S01: Correct performance bands",
            result.predictedBand().equals("Low")
            && result.targetBand().equals("Medium"));

        check("UT-S02: Correct peer count",
            result.peerCount() == 2);

        check("UT-S03: Correct gap data",
            result.gaps().size() == 5
            && Arrays.equals(result.gaps().get("studyHours"),
                new double[]{4, 6, 2})
            && Arrays.equals(result.gaps().get("extracurricularHours"),
                new double[]{2, 2, 0})
            && Arrays.equals(result.gaps().get("sleepHours"),
                new double[]{7, 8, 1})
            && Arrays.equals(result.gaps().get("socialHours"),
                new double[]{5, 3, -2})
            && Arrays.equals(result.gaps().get("physicalActivityHours"),
                new double[]{2, 1, -1}));

        check("UT-S04: Correct recommendation",
            result.recommendation().equals(String.join(
                System.lineSeparator(),
                "Increase study hours by 2.00 to 6.00 hours per day.",
                "Increase sleep hours by 1.00 to 8.00 hours per day.",
                "Decrease social hours by 2.00 to 3.00 hours per day.",
                "Decrease physical activity hours by 1.00 to 1.00 hours per day."
            )));

        check("UT-S05: Correct original plan",
            Arrays.equals(result.originalPlan(),
                new double[]{6, 2, 8, 3, 1}));

        Result medium = RecommendationService.generate(
            user, "Medium", students);

        check("UT-S06: Medium to High",
            medium.targetBand().equals("High")
            && medium.peerCount() == 1
            && Arrays.equals(medium.originalPlan(),
                new double[]{6, 2, 8, 3, 2}));

        Result high = RecommendationService.generate(
            user, "High", students);

        check("UT-S07: Highest-band peers and gaps without a higher target",
            high.targetBand() == null
            && high.peerCount() == 1
            && high.peers().get(0).band.equals("High")
            && Arrays.equals(high.gaps().get("studyHours"), new double[]{4, 6, 2})
            && high.originalPlan().length == 0
            && high.recommendation().equals(
                "You are already in the highest performance band."));

        Result empty = RecommendationService.generate(
            user, "Low", List.of());

        check("UT-S08: No eligible peers",
            empty.targetBand().equals("Medium")
            && empty.peerCount() == 0
            && empty.gaps().isEmpty()
            && empty.originalPlan().length == 0
            && empty.recommendation().equals(
                "No eligible next-band peers were found."));

        expectError("UT-S09: Null habit data",
            () -> RecommendationService.generate(
                null, "Low", students));

        expectError("UT-S10: Incorrect number of habits",
            () -> RecommendationService.generate(
                new double[]{4, 2}, "Low", students));

        expectError("UT-S11: Negative hours",
            () -> RecommendationService.generate(
                new double[]{-1, 2, 7, 5, 2},
                "Low", students));

        expectError("UT-S12: Hours above 24",
            () -> RecommendationService.generate(
                new double[]{25, 2, 7, 5, 2},
                "Low", students));

        expectError("UT-S13: Invalid numeric value",
            () -> RecommendationService.generate(
                new double[]{Double.NaN, 2, 7, 5, 2},
                "Low", students));

        expectError("UT-S14: Null performance band",
            () -> RecommendationService.generate(
                user, null, students));

        expectError("UT-S15: Null dataset",
            () -> RecommendationService.generate(
                user, "Low", null));

        expectError("UT-S16: Unknown performance band",
            () -> RecommendationService.generate(
                user, "Unknown", students));

        return cases;
    }

    private void check(String name, boolean passed) {
        cases.add(DynamicTest.dynamicTest(name, () -> assertTrue(passed)));
    }

    private void expectError(String name, Runnable action) {
        cases.add(DynamicTest.dynamicTest(name, () -> assertThrows(IllegalArgumentException.class, action::run)));
    }
}
