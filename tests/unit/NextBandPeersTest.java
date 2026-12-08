import records.Student;
import recommendation.NextBandPeers;
import java.util.Objects;

public class NextBandPeersTest {

    public static void main(String[] args) {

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

        System.out.println("All 7 unit tests passed.");
    }

    static void check(String name, Object expected,
                      Object actual) {

        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(name
                + ": Expected " + expected
                + ", but got " + actual);
        }

        System.out.println("PASS: " + name);
    }
}
