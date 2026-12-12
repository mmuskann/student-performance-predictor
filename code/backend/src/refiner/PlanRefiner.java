package refiner;

import java.util.ArrayList;
import java.util.List;
import records.Student;

// Spec F (FR-3): look for a smaller change than the original plan that the forest
// still puts in the next band. It starts from the results of FR-2: the closest
// next-band peer (first student from NextBandPeers.findNextBandPeers) and the
// original plan (Recommendation.getOriginalPlan).
public class PlanRefiner {

    private final Student user;   // the user's hours and stress level (band not known yet)
    private final Student closestPeer;
    private final double[] originalPlan;
    private final BandPredictor predictor;

    private double[] refinedPlan;
    private double originalAdjustment;
    private double refinedAdjustment;

    public PlanRefiner(Student user, Student closestPeer, double[] originalPlan, BandPredictor predictor) {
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

    // The app compares the peer average and plans based on each of the ten peers.
    // The average is one option, not a limit on how much a useful plan can change.
    public static double[] findPlan(Student user, List<Student> peers, String targetBand,
            double[] originalPlan, BandPredictor predictor) {
        List<double[]> candidates = new ArrayList<>();
        candidates.add(originalPlan);
        for (Student peer : peers) {
            candidates.addAll(generateCandidates(user, peer));
        }

        double[] current = habitsOf(user);
        double[] bestPlan = null;
        double bestAdjustment = Double.POSITIVE_INFINITY;
        for (double[] candidate : candidates) {
            double[] plan = roundToDisplayHours(candidate);
            if (plan == null) {
                continue;
            }
            double adjustment = calculateAdjustment(plan, current);
            if (adjustment >= bestAdjustment) {
                continue;
            }
            Student changed = new Student(plan[0], plan[1], plan[2],
                    plan[3], plan[4], user.stressLevel, null);
            if (targetBand.equals(predictor.predict(changed))) {
                bestPlan = plan;
                bestAdjustment = adjustment;
            }
        }
        return bestPlan;
    }

    // Add up hundredths of an hour as whole numbers so the 24-hour check is exact.
    private static double[] roundToDisplayHours(double[] candidate) {
        double[] plan = new double[5];
        long total = 0;
        for (int i = 0; i < plan.length; i++) {
            double hours = candidate[i];
            if (!Double.isFinite(hours) || hours < 0 || hours > 24) {
                return null;
            }
            long hundredths = Math.round(hours * 100);
            total += hundredths;
            plan[i] = hundredths / 100.0;
        }
        if (total > 2400) {
            return null;
        }
        return plan;
    }

    // For each habit: v = s + f(u - s) with f = 0, 0.25, 0.5, 0.75, 1.
    // Then every combination of one value per habit, without duplicates.
    public ArrayList<double[]> generateCandidates() {
        return generateCandidates(user, closestPeer);
    }

    private static ArrayList<double[]> generateCandidates(Student user, Student closestPeer) {
        double[] u = habitsOf(user);
        double[] s = habitsOf(closestPeer);

        double[] factors = {0, 0.25, 0.5, 0.75, 1};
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
        return calculateAdjustment(plan, habitsOf(user));
    }

    public static double calculateAdjustment(double[] plan, double[] current) {
        double sum = 0;
        for (int i = 0; i < 5; i++) {
            double difference = plan[i] - current[i];
            sum += difference * difference;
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
