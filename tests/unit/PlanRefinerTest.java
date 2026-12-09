import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import refiner.PlanRefiner;
import org.junit.jupiter.api.Test;

// Assignment 3, section 2.8
// User U = (7, 2, 8, 3, 4), closest peer P1 = (8, 2, 7, 3, 4), original plan R = (9, 1, 7, 3, 4)
public class PlanRefinerTest {

    private static final double[] R = {9.0, 1.0, 7.0, 3.0, 4.0};

    private PlanRefiner refiner(models.RandomForest forest) {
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
