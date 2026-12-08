package recommendation;

import java.util.Map;
import java.util.Locale;

public class Recommendation {

    private static final String[] HABITS = {
        "studyHours",
        "extracurricularHours",
        "sleepHours",
        "socialHours",
        "physicalActivityHours"
    };

    private static final String[] LABELS = {
        "study",
        "extracurricular activity",
        "sleep",
        "social",
        "physical activity"
    };

    public static String generateRecommendation(
            Map<String, double[]> gaps) {

        validateGaps(gaps);

        StringBuilder recommendation = new StringBuilder();

        for (int i = 0; i < HABITS.length; i++) {

            double[] values = gaps.get(HABITS[i]);

            double target = values[1];
            double gap = values[2];

            if (gap > 0) {

                recommendation.append(String.format(
                    Locale.US,
                    "Increase %s hours by %.2f to %.2f hours per day.%n",
                    LABELS[i], gap, target));

            } else if (gap < 0) {

                recommendation.append(String.format(
                    Locale.US,
                    "Decrease %s hours by %.2f to %.2f hours per day.%n",
                    LABELS[i], Math.abs(gap), target));
            }
        }

        if (recommendation.length() == 0) {
            return "No habit changes are needed.";
        }

        return recommendation.toString().trim();
    }

    public static double[] getOriginalPlan(
            Map<String, double[]> gaps) {

        validateGaps(gaps);

        double[] originalPlan = new double[5];

        for (int i = 0; i < HABITS.length; i++) {
            originalPlan[i] = gaps.get(HABITS[i])[1];
        }

        return originalPlan;
    }

    private static void validateGaps(
            Map<String, double[]> gaps) {

        if (gaps == null || gaps.size() != 5) {
            throw new IllegalArgumentException(
                "Five habit gaps are required");
        }

        for (String habit : HABITS) {

            double[] values = gaps.get(habit);

            if (values == null || values.length != 3) {
                throw new IllegalArgumentException(
                    "Invalid gap data for " + habit);
            }
        }
    }
}
