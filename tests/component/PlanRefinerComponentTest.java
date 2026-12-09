import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import recommendation.NextBandPeers;
import recommendation.PerformanceGapAnalysis;
import recommendation.Recommendation;
import records.Student;
import records.User;
import refiner.PlanRefiner;
import org.junit.jupiter.api.Test;

// Assignment 3, section 2.9: "Recommendation to refined plan".
// FR-2 (Aman's recommendation classes) feeds FR-3 (the Plan Refiner).
public class PlanRefinerComponentTest {

    @Test
    void recommendationToRefinedPlan() {
        User u = PlanRefinerTestData.userU();
        double[] userHabits = {u.studyHours, u.extracurricularHours, u.sleepHours,
                u.socialHours, u.physicalActivityHours};

        // FR-2: peers, gaps and the original plan for a Medium user
        ArrayList<Student> peers = NextBandPeers.findNextBandPeers(
                userHabits, "Medium", PlanRefinerTestData.t4().getStudents());
        LinkedHashMap<String, double[]> gaps = PerformanceGapAnalysis.calculateGaps(userHabits, peers);
        double[] originalPlan = Recommendation.getOriginalPlan(gaps);

        assertEquals(101, peers.get(0).studentId);   // closest peer is P1
        assertArrayEquals(new double[] {9.0, 1.0, 7.0, 3.0, 4.0}, originalPlan, 0.0001);

        // FR-3: refine using the closest peer and the original plan
        PlanRefiner pr = new PlanRefiner(u, peers.get(0), originalPlan,
                new PlanRefinerTestData.StudyForest());
        assertTrue(pr.refine());
        assertArrayEquals(new double[] {7.5, 2.0, 7.5, 3.0, 4.0}, pr.getRefinedPlan(), 0.0001);
        assertEquals(0.7071, pr.getRefinedAdjustment(), 0.0001);
    }
}
