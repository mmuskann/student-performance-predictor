import static org.junit.jupiter.api.Assertions.*;

import recommendation.RecommendationService;
import records.Student;
import refiner.PlanRefiner;
import org.junit.jupiter.api.Test;

// Assignment 3, section 2.9: "Recommendation to refined plan".
// FR-2 (Aman's recommendation classes) feeds FR-3 (the Plan Refiner).
public class PlanRefinerComponentTest {

    @Test
    void recommendationToRefinedPlan() {
        Student u = PlanRefinerTestData.userU();
        double[] userHabits = {u.studyHours, u.extracurricularHours, u.sleepHours,
                u.socialHours, u.physicalActivityHours};

        var result = RecommendationService.generate(
                userHabits, "Medium", PlanRefinerTestData.t4().getStudents());
        assertEquals("High", result.targetBand());
        assertEquals(101, result.peers().get(0).studentId);

        var predictor = new PlanRefinerTestData.StudyForest();
        double[] plan = PlanRefiner.findPlan(u, result.peers(), result.targetBand(), predictor);
        assertArrayEquals(new double[] {7.5, 1.75, 7.75, 3.0, 4.0}, plan, 0.0001);
        assertEquals("High", predictor.predict(new Student(plan[0], plan[1], plan[2],
                plan[3], plan[4], u.stressLevel, null)));
    }
}
