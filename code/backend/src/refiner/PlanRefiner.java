package refiner;

import java.util.ArrayList;
import records.Student;
import records.User;
import tree.RandomForest;

// Spec F (FR-3): look for a smaller change than the original plan that the forest
// still puts in the next band. It starts from the results of FR-2: the closest
// next-band peer (first student from NextBandPeers.findNextBandPeers) and the
// original plan (Recommendation.getOriginalPlan).
public class PlanRefiner {

    private final User user;
    private final Student closestPeer;
    private final double[] originalPlan;
    private final BandPredictor predictor;
    private final double[] factors = {0, 0.25, 0.5, 0.75, 1};

    private double[] refinedPlan;
    private double originalAdjustment;
    private double refinedAdjustment;

    public PlanRefiner(User user, Student closestPeer, double[] originalPlan, BandPredictor predictor) {
        this.user = user;
        this.closestPeer = closestPeer;
        this.originalPlan = originalPlan.clone();
        this.predictor = predictor;
    }

    // Returns true if a better plan was found.
    public boolean refine() {
        String nextBand = closestPeer.band;   // the closest peer is always in the next band
        originalAdjustment = calculateAdjustment(originalPlan);
        refinedPlan = null;
        refinedAdjustment = 0;

        for (double[] candidate : generateCandidates()) {
            if (!isValid(candidate)) {
                continue;
            }
            double adjustment = calculateAdjustment(candidate);
            if (adjustment >= originalAdjustment) {
                continue;   // not a smaller change than the original plan
            }

            // the forest gets the candidate hours plus the user's own stress level
            Student test = new Student(candidate[0], candidate[1], candidate[2],
                    candidate[3], candidate[4], user.stressLevel, null);
            if (!predictor.predict(test).equals(nextBand)) {
                continue;
            }

            if (refinedPlan == null
                    || adjustment < refinedAdjustment - 1e-9
                    || (Math.abs(adjustment - refinedAdjustment) < 1e-9 && comesFirst(candidate, refinedPlan))) {
                refinedPlan = candidate;
                refinedAdjustment = adjustment;
            }
        }
        return refinedPlan != null;
    }

    // For each habit: v = s + f(u - s) with f = 0, 0.25, 0.5, 0.75, 1.
    // Then every combination of one value per habit, without duplicates.
    public ArrayList<double[]> generateCandidates() {
        double[] u = habitsOf(user);
        double[] s = habitsOf(closestPeer);

        ArrayList<ArrayList<Double>> values = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            ArrayList<Double> habitValues = new ArrayList<>();
            for (double f : factors) {
                double v = Math.round((s[i] + f * (u[i] - s[i])) * 10000.0) / 10000.0;
                if (!habitValues.contains(v)) {
                    habitValues.add(v);
                }
            }
            values.add(habitValues);
        }

        ArrayList<double[]> candidates = new ArrayList<>();
        for (double v1 : values.get(0)) {
            for (double v2 : values.get(1)) {
                for (double v3 : values.get(2)) {
                    for (double v4 : values.get(3)) {
                        for (double v5 : values.get(4)) {
                            candidates.add(new double[] {v1, v2, v3, v4, v5});
                        }
                    }
                }
            }
        }
        return candidates;
    }

    // Every hour from 0 to 24 and the five hours together 24 or less.
    public boolean isValid(double[] plan) {
        double total = 0;
        for (double hours : plan) {
            if (hours < 0 || hours > 24) {
                return false;
            }
            total += hours;
        }
        return total <= 24 + 1e-9;
    }

    // Distance in hours between a plan and the user's current habits.
    public double calculateAdjustment(double[] plan) {
        double[] u = habitsOf(user);
        double sum = 0;
        for (int i = 0; i < 5; i++) {
            sum += (plan[i] - u[i]) * (plan[i] - u[i]);
        }
        return Math.sqrt(sum);
    }

    public double[] getRefinedPlan() {
        return refinedPlan == null ? null : refinedPlan.clone();
    }

    public double getOriginalAdjustment() {
        return originalAdjustment;
    }

    public double getRefinedAdjustment() {
        return refinedAdjustment;
    }

    private static double[] habitsOf(User user) {
        return new double[] {user.studyHours, user.extracurricularHours, user.sleepHours,
                user.socialHours, user.physicalActivityHours};
    }

    private static double[] habitsOf(Student student) {
        return new double[] {student.studyHours, student.extracurricularHours, student.sleepHours,
                student.socialHours, student.physicalActivityHours};
    }

    // Tie-break: the plan with the smaller values, compared habit by habit.
    private boolean comesFirst(double[] a, double[] b) {
        for (int i = 0; i < 5; i++) {
            if (a[i] != b[i]) {
                return a[i] < b[i];
            }
        }
        return false;
    }
}
