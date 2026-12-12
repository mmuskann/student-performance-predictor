import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import static org.junit.jupiter.api.Assertions.*;
import records.Student;
import recommendation.NextBandPeers;
import java.util.ArrayList;
import java.util.List;

public class NextBandPeersTest {

    private final java.util.ArrayList<DynamicTest> cases = new java.util.ArrayList<>();

    @TestFactory
    java.util.List<DynamicTest> cases() {

        double[] user = {4, 2, 8, 3, 1};

        check("UT-C01: Identical habits", 0.0,
            NextBandPeers.calculateDistance(user,
                new Student(4, 2, 8, 3, 1, 1, "Medium")));

        check("UT-C02: Stress is excluded", 0.0,
            NextBandPeers.calculateDistance(user,
                new Student(4, 2, 8, 3, 1, 2, "Medium")));

        check("UT-C03: Euclidean distance", 5.0,
            NextBandPeers.calculateDistance(user,
                new Student(7, 2, 4, 3, 1, 1, "Medium")));

        check("UT-C04: Physical activity included", 2.0,
            NextBandPeers.calculateDistance(user,
                new Student(4, 2, 8, 3, 3, 1, "Medium")));

        check("UT-C05: Low band", "Medium",
            NextBandPeers.nextBand("Low"));

        check("UT-C06: Medium band", "High",
            NextBandPeers.nextBand("Medium"));

        check("UT-C07: High band", null,
            NextBandPeers.nextBand("High"));

        // Test next-band peer selection
        ArrayList<Student> candidates = new ArrayList<>(List.of(
            new Student(30, 6, 2, 8, 3, 1, 1, "Medium"),
            new Student(20, 5, 2, 8, 3, 1, 2, "Medium"),
            new Student(10, 5, 2, 8, 3, 1, 0, "Medium"),
            new Student(40, 4, 2, 8, 3, 1, 1, "Low"),
            new Student(50, 4, 2, 8, 3, 1, 1, "High")
        ));

        ArrayList<Student> original = new ArrayList<>(candidates);

        // UT-C08: Filter, sort and break ties by student ID
        check("UT-C08: Correct peer order",
            List.of(10, 20, 30),
            NextBandPeers.findNextBandPeers(user, "Low", candidates)
                .stream().map(s -> s.studentId).toList());

        // UT-C09: Medium users receive High peers
        check("UT-C09: Medium to High",
            List.of(50),
            NextBandPeers.findNextBandPeers(user, "Medium", candidates)
                .stream().map(s -> s.studentId).toList());

        // UT-C10: High users have no higher band
        check("UT-C10: High band returns empty",
            0,
            NextBandPeers.findNextBandPeers(user, "High", candidates).size());

        // UT-C11: No matching peers
        check("UT-C11: No eligible peers",
            0,
            NextBandPeers.findNextBandPeers(user, "Low",
                List.of(candidates.get(3), candidates.get(4))).size());

        // Create 12 eligible students
        ArrayList<Student> many = new ArrayList<>();

        for (int i = 12; i >= 1; i--) {
            many.add(new Student(
                i, 4 + i * 0.25, 2, 8, 3, 1, 1, "Medium"));
        }

        // UT-C12: Return exactly the ten closest
        check("UT-C12: Top ten closest peers",
            List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
            NextBandPeers.findNextBandPeers(user, "Low", many)
                .stream().map(s -> s.studentId).toList());

        // UT-C13: Exactly ten eligible students
        check("UT-C13: Exactly ten candidates",
            10,
            NextBandPeers.findNextBandPeers(user, "Low",
                many.subList(2, 12)).size());

        // UT-C14: Original dataset remains unchanged
        check("UT-C14: Dataset unchanged",
            original, candidates);

        // UT-C15: Empty dataset
        check("UT-C15: Empty dataset",
            0,
            NextBandPeers.findNextBandPeers(
                user, "Low", List.of()).size());

        return cases;
    }

    private void check(String name, Object expected, Object actual) {
        cases.add(DynamicTest.dynamicTest(name, () -> assertEquals(expected, actual)));
    }
}
