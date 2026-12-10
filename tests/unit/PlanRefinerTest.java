import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import refiner.PlanRefiner;
import org.junit.jupiter.api.Test;

// Assignment 3, section 2.8
// User U = (7, 2, 8, 3, 4), closest peer P1 = (8, 2, 7, 3, 4), original plan R = (9, 1, 7, 3, 4)
public class PlanRefinerTest {

    private static final double[] R = {9.0, 1.0, 7.0, 3.0, 4.0};

    private PlanRefiner refiner(refiner.BandPredictor forest) {
        return new PlanRefiner(PlanRefinerTestData.userU(), PlanRefinerTestData.p1(), R, forest);
    }

    // "Original distance A0"
    @Test
    void originalDistance() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.FixedForest("Medium"));
        // sqrt(2^2 + 1^2 + 1^2) = sqrt(6)
        assertEquals(2.4495, pr.calculateAdjustment(R), 0.0001);
    }

    // "Candidate plans"
    @Test
    void candidatePlans() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.FixedForest("Medium"));
        ArrayList<double[]> plans = pr.generateCandidates();

        // 5 study values x 5 sleep values; the other three habits are the same for U and P1
        assertEquals(25, plans.size());
        assertTrue(contains(plans, new double[] {7.5, 2.0, 7.5, 3.0, 4.0}));
    }

    // "Valid plan check"
    @Test
    void validPlanCheck() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.FixedForest("Medium"));
        assertTrue(pr.isValid(new double[] {8.0, 2.0, 7.0, 3.0, 4.0}));    // total 24
        assertFalse(pr.isValid(new double[] {8.0, 2.0, 8.0, 3.0, 4.0}));   // total 25
    }

    // "Refine" (a): a better plan exists
    @Test
    void refineFindsPlan() {
        PlanRefiner pa = refiner(new PlanRefinerTestData.StudyForest());
        assertTrue(pa.refine());
        assertArrayEquals(new double[] {7.5, 2.0, 7.5, 3.0, 4.0}, pa.getRefinedPlan(), 0.0001);
        assertEquals(0.7071, pa.getRefinedAdjustment(), 0.0001);
        assertEquals(2.4495, pa.getOriginalAdjustment(), 0.0001);
    }

    // "Refine" (b): no plan reaches the next band
    @Test
    void refineFindsNothing() {
        PlanRefiner pb = refiner(new PlanRefinerTestData.FixedForest("Medium"));
        assertFalse(pb.refine());
        assertNull(pb.getRefinedPlan());
    }

    // TC18: changing the caller's array after the constructor does not change the refiner
    @Test
    void originalPlanIsCopied() {
        double[] r = R.clone();
        PlanRefiner pr = new PlanRefiner(PlanRefinerTestData.userU(), PlanRefinerTestData.p1(), r,
                new PlanRefinerTestData.StudyForest());
        r[0] = 100;
        pr.refine();
        assertEquals(2.4495, pr.getOriginalAdjustment(), 0.0001);
    }

    // TC19: changing the returned plan does not change the refiner
    @Test
    void refinedPlanIsCopied() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.StudyForest());
        pr.refine();
        double[] plan = pr.getRefinedPlan();
        plan[0] = -1;
        assertEquals(7.5, pr.getRefinedPlan()[0], 0.0001);
    }

    // TC20: zero hours for a habit is allowed
    @Test
    void zeroHoursIsValid() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.FixedForest("Medium"));
        assertTrue(pr.isValid(new double[] {8.0, 0.0, 8.0, 4.0, 4.0}));   // total 24
    }

    // TC21: a plan with the same change as the original plan is not "smaller"
    // R = P1, so A0 = sqrt(2). Only P1 itself reaches High, and its change is also sqrt(2).
    @Test
    void equalChangeIsNotAccepted() {
        double[] p1Plan = {8.0, 2.0, 7.0, 3.0, 4.0};
        PlanRefiner pr = new PlanRefiner(PlanRefinerTestData.userU(), PlanRefinerTestData.p1(), p1Plan,
                new PlanRefinerTestData.OnlyPeerForest());
        assertFalse(pr.refine());
        assertNull(pr.getRefinedPlan());
    }

    // TC22: the forest gets the plan's sleep hours in the sleep position
    // Forest votes High when 7 <= sleep <= 7.5. Closest such plan: (7, 2, 7.5, 3, 4), change 0.5.
    @Test
    void forestGetsCorrectSleepHours() {
        PlanRefiner pr = refiner(new PlanRefinerTestData.SleepForest());
        assertTrue(pr.refine());
        assertArrayEquals(new double[] {7.0, 2.0, 7.5, 3.0, 4.0}, pr.getRefinedPlan(), 0.0001);
        assertEquals(0.5, pr.getRefinedAdjustment(), 0.0001);
    }

    // TC23: when two plans have the same change, the one with smaller values (habit by habit) wins
    // User (7, 2, 8, 3, 3), peer (8, 2, 7, 3, 3). Forest votes High when study >= 7.25 or sleep <= 7.75.
    // (7.25, 2, 8, 3, 3) and (7, 2, 7.75, 3, 3) both change 0.25; study 7 < 7.25, so the second wins.
    @Test
    void tieGoesToSmallerValues() {
        records.Student user = new records.Student(7.0, 2.0, 8.0, 3.0, 3.0, 1, null);
        records.Student peer = new records.Student(102, 8.0, 2.0, 7.0, 3.0, 3.0, 2, "High");
        PlanRefiner pr = new PlanRefiner(user, peer, new double[] {9.0, 1.0, 7.0, 3.0, 3.0},
                new PlanRefinerTestData.StudyOrSleepForest());
        assertTrue(pr.refine());
        assertArrayEquals(new double[] {7.0, 2.0, 7.75, 3.0, 3.0}, pr.getRefinedPlan(), 0.0001);
        assertEquals(0.25, pr.getRefinedAdjustment(), 0.0001);
    }

    private boolean contains(ArrayList<double[]> plans, double[] wanted) {
        for (double[] plan : plans) {
            boolean same = true;
            for (int i = 0; i < 5; i++) {
                if (Math.abs(plan[i] - wanted[i]) > 0.0001) {
                    same = false;
                }
            }
            if (same) {
                return true;
            }
        }
        return false;
    }
}
