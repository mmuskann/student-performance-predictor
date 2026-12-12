import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import static org.junit.jupiter.api.Assertions.*;
import recommendation.Recommendation;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Arrays;

public class RecommendationTest {

    private final java.util.ArrayList<DynamicTest> cases = new java.util.ArrayList<>();

    @TestFactory
    java.util.List<DynamicTest> cases() {

        Map<String, double[]> gaps = createGaps();

        String result =
            Recommendation.generateRecommendation(gaps);

        String study =
            "Increase study hours by 2.00 to 6.00 hours per day.";

        String sleep =
            "Increase sleep hours by 1.00 to 8.00 hours per day.";

        String social =
            "Decrease social hours by 2.00 to 3.00 hours per day.";

        check("UT-E01: Increase study hours", true,
            result.contains(study));

        check("UT-E02: Increase sleep hours", true,
            result.contains(sleep));

        check("UT-E03: Decrease social hours", true,
            result.contains(social));

        check("UT-E04: Zero gaps excluded", true,
            !result.contains("extracurricular")
            && !result.contains("physical activity"));

        check("UT-E05: Complete recommendation",
            String.join(System.lineSeparator(),
                study, sleep, social), result);

        double[] plan =
            Recommendation.getOriginalPlan(gaps);

        check("UT-E06: Original recommended plan", true,
            Arrays.equals(
                new double[]{6, 2, 8, 3, 2}, plan));

        plan[0] = 99;

        check("UT-E07: Original gap data unchanged", 6.0,
            gaps.get("studyHours")[1]);

        Map<String, double[]> zeroGaps = createGaps();

        for (double[] values : zeroGaps.values()) {
            values[1] = values[0];
            values[2] = 0;
        }

        check("UT-E08: All gaps are zero",
            "No habit changes are needed.",
            Recommendation.generateRecommendation(zeroGaps));

        Map<String, double[]> fractional = createGaps();

        fractional.put("extracurricularHours",
            new double[]{2, 2.25, 0.25});

        fractional.put("physicalActivityHours",
            new double[]{2, 1.5, -0.5});

        String decimalResult =
            Recommendation.generateRecommendation(fractional);

        check("UT-E09: Decimal recommendations", true,
            decimalResult.contains(
                "Increase extracurricular activity hours by 0.25 to 2.25 hours per day.")
            && decimalResult.contains(
                "Decrease physical activity hours by 0.50 to 1.50 hours per day."));

        expectError("UT-E10: Null gap data",
            () -> Recommendation.generateRecommendation(null));

        Map<String, double[]> missing = createGaps();
        missing.remove("studyHours");
        missing.put("unknown", new double[]{4, 6, 2});

        expectError("UT-E11: Missing required habit",
            () -> Recommendation.generateRecommendation(missing));

        Map<String, double[]> invalid = createGaps();
        invalid.put("studyHours", new double[]{4, 6});

        expectError("UT-E12: Invalid gap array",
            () -> Recommendation.getOriginalPlan(invalid));

        return cases;
    }

    static Map<String, double[]> createGaps() {

        Map<String, double[]> gaps = new LinkedHashMap<>();

        gaps.put("studyHours", new double[]{4, 6, 2});
        gaps.put("extracurricularHours", new double[]{2, 2, 0});
        gaps.put("sleepHours", new double[]{7, 8, 1});
        gaps.put("socialHours", new double[]{5, 3, -2});
        gaps.put("physicalActivityHours", new double[]{2, 2, 0});

        return gaps;
    }

    private void check(String name, Object expected, Object actual) {
        cases.add(DynamicTest.dynamicTest(name, () -> {
            if (expected instanceof double[] expectedHours && actual instanceof double[] actualHours) {
                assertArrayEquals(expectedHours, actualHours);
            } else {
                assertEquals(expected, actual);
            }
        }));
    }

    private void expectError(String name, Runnable action) {
        cases.add(DynamicTest.dynamicTest(name, () -> assertThrows(IllegalArgumentException.class, action::run)));
    }
}
